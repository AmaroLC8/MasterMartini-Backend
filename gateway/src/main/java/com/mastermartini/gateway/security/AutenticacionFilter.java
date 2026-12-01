package com.mastermartini.gateway.security;

import com.mastermartini.gateway.exception.ApiException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

// Filtro de seguridad que se ejecuta en TODAS las peticiones antes de reenviarlas a un microservicio:
// 1) Borra los headers X-Usuario-Id y X-Usuario-Rol que mande el cliente (así nadie se hace pasar por otro).
// 2) Si la ruta es pública, la deja pasar sin token; si trae un token válido, igual agrega el usuario.
// 3) Si no, exige "Authorization: Bearer <token>", lo valida y agrega X-Usuario-Id y X-Usuario-Rol.
// Los microservicios siguen leyendo X-Usuario-Id como antes, pero ahora solo el gateway puede ponerlo.
// @Component: registra el filtro en Spring; al ser GlobalFilter, el gateway lo aplica a todas las rutas.
@Component
public class AutenticacionFilter implements GlobalFilter, Ordered {

    public static final String HEADER_USUARIO_ID = "X-Usuario-Id";
    public static final String HEADER_USUARIO_ROL = "X-Usuario-Rol";
    private static final String PREFIJO_BEARER = "Bearer ";
    private static final String SESION_INVALIDA = "Sesión inválida o expirada, vuelve a iniciar sesión";

    // POST públicos: crear cuenta, iniciar sesión y recuperar la contraseña.
    private static final List<String> POST_PUBLICOS = List.of(
            "/api/usuarios/registro",
            "/api/usuarios/login",
            "/api/usuarios/recuperar",
            "/api/usuarios/restablecer"
    );

    // GET públicos: el catálogo se ve sin iniciar sesión (incluye GET /api/cursos/{id}/preguntas).
    private static final List<String> GET_PUBLICOS = List.of("/api/cursos", "/api/recetas", "/api/productos");

    private final JwtService jwtService;

    // Spring entrega el validador de tokens por el constructor.
    public AutenticacionFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    // Revisa cada petición según los 3 pasos descritos arriba.
    // Mono: respuesta "reactiva" de WebFlux; Mono.error(...) corta la petición y la envía a GlobalErrorHandler.
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 1) Copia de la petición sin los headers de identidad que mandó el cliente.
        ServerHttpRequest peticion = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(HEADER_USUARIO_ID);
                    headers.remove(HEADER_USUARIO_ROL);
                })
                .build();

        // 2) Ruta pública: con token válido se agrega el usuario; sin token o con uno inválido sigue como anónimo.
        Claims claims = leerToken(peticion);
        if (esPublica(peticion)) {
            ServerHttpRequest publica = claims != null ? agregarUsuario(peticion, claims) : peticion;
            return chain.filter(exchange.mutate().request(publica).build());
        }

        // 3) Ruta protegida: sin un token válido se responde 401.
        if (claims == null) {
            return Mono.error(new ApiException(HttpStatus.UNAUTHORIZED, SESION_INVALIDA));
        }

        // Token válido: se agrega quién es el usuario y se reenvía al microservicio.
        return chain.filter(exchange.mutate().request(agregarUsuario(peticion, claims)).build());
    }

    // Lee y valida "Authorization: Bearer <token>"; devuelve null si falta, es inválido o no trae id y rol.
    private Claims leerToken(ServerHttpRequest peticion) {
        String authorization = peticion.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(PREFIJO_BEARER)) {
            return null;
        }
        try {
            Claims claims = jwtService.validar(authorization.substring(PREFIJO_BEARER.length()).trim());
            return claims.getSubject() != null && claims.get("rol", String.class) != null ? claims : null;
        } catch (JwtException | IllegalArgumentException ex) {
            // Firma incorrecta (token alterado), token vencido o texto que no es un JWT.
            return null;
        }
    }

    // Copia la petición agregando X-Usuario-Id y X-Usuario-Rol sacados del token.
    private ServerHttpRequest agregarUsuario(ServerHttpRequest peticion, Claims claims) {
        return peticion.mutate()
                .header(HEADER_USUARIO_ID, claims.getSubject())
                .header(HEADER_USUARIO_ROL, claims.get("rol", String.class))
                .build();
    }

    // Indica si la petición se puede hacer sin token.
    private boolean esPublica(ServerHttpRequest peticion) {
        String ruta = peticion.getURI().getPath();
        if (ruta.contains("..")) {
            return false; // Evita trucos como /api/cursos/../usuarios para saltarse el token
        }
        if (HttpMethod.POST.equals(peticion.getMethod())) {
            return POST_PUBLICOS.contains(ruta);
        }
        if (HttpMethod.GET.equals(peticion.getMethod())) {
            return GET_PUBLICOS.stream().anyMatch(base -> ruta.equals(base) || ruta.startsWith(base + "/"));
        }
        return false;
    }

    // Se ejecuta antes que cualquier otro filtro del gateway (incluido el que reenvía la petición).
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
