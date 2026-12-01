package com.mastermartini.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

// Valida los tokens JWT que crea el microservicio usuarios.
// Usa la misma clave JWT_SECRET: si la firma no coincide, el token fue alterado o lo firmó otro.
// @Component: registra la clase en Spring para poder inyectarla en AutenticacionFilter.
@Component
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    // HS256 necesita una clave de al menos 256 bits (32 caracteres).
    private static final int LARGO_MINIMO_CLAVE = 32;

    private final SecretKey clave;

    // @Value: lee jwt.secret de application.properties (viene de la variable de entorno JWT_SECRET).
    // Si la clave falta o es corta, lanza un error y el gateway no arranca.
    public JwtService(@Value("${jwt.secret}") String secreto) {
        if (secreto == null || secreto.isBlank() || secreto.length() < LARGO_MINIMO_CLAVE) {
            String mensaje = "Falta la variable de entorno JWT_SECRET o tiene menos de " + LARGO_MINIMO_CLAVE
                    + " caracteres. Configúrala en IntelliJ (Run -> Edit Configurations -> Environment variables)"
                    + " con el mismo valor en usuarios y gateway.";
            log.error(mensaje);
            throw new IllegalStateException(mensaje);
        }
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
    }

    // Revisa la firma y el vencimiento del token y devuelve su contenido (subject = id, claim "rol").
    // Si el token es inválido, está alterado o venció, jjwt lanza una JwtException.
    public Claims validar(String token) {
        return Jwts.parser()
                .verifyWith(clave)           // Comprueba la firma con JWT_SECRET
                .build()
                .parseSignedClaims(token)    // Rechaza tokens sin firma, alterados o vencidos
                .getPayload();
    }
}
