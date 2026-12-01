package com.mastermartini.usuarios.config;

import com.mastermartini.usuarios.model.Rol;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

// Crea el token JWT que la app recibe al iniciar sesión o registrarse.
// El token va firmado con HS256 usando la clave JWT_SECRET; el gateway la usa para comprobar que no fue alterado.
// Contenido: subject = id del usuario, claim "rol" = su rol, y la fecha de vencimiento.
// @Component: registra la clase en Spring para poder inyectarla en UsuarioService.
@Component
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    // HS256 necesita una clave de al menos 256 bits (32 caracteres).
    private static final int LARGO_MINIMO_CLAVE = 32;

    private final SecretKey clave;
    private final Duration duracion;

    // @Value: lee jwt.secret y jwt.expiracion-horas de application.properties.
    // Si la clave falta o es corta, lanza un error y el microservicio no arranca.
    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.expiracion-horas}") long expiracionHoras) {
        if (secreto == null || secreto.isBlank() || secreto.length() < LARGO_MINIMO_CLAVE) {
            String mensaje = "Falta la variable de entorno JWT_SECRET o tiene menos de " + LARGO_MINIMO_CLAVE
                    + " caracteres. Configúrala en IntelliJ (Run -> Edit Configurations -> Environment variables)"
                    + " con el mismo valor en usuarios y gateway.";
            log.error(mensaje);
            throw new IllegalStateException(mensaje);
        }
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracion = Duration.ofHours(expiracionHoras);
    }

    // Genera un token firmado para el usuario indicado, válido por jwt.expiracion-horas.
    public String generarToken(Long idUsuario, Rol rol) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(idUsuario))                // Quién es: id del usuario
                .claim("rol", rol.name())                          // Qué puede hacer: CLIENTE, INSTRUCTOR...
                .issuedAt(Date.from(ahora))                        // Cuándo se creó
                .expiration(Date.from(ahora.plus(duracion)))       // Cuándo vence
                .signWith(clave, Jwts.SIG.HS256)                   // Firma HS256 con JWT_SECRET
                .compact();                                        // Lo convierte en el texto xxxxx.yyyyy.zzzzz
    }
}
