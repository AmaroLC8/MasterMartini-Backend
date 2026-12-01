package com.mastermartini.gateway;

import com.mastermartini.gateway.security.JwtService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertThrows;

// Pruebas del filtro de seguridad y de los errores del gateway, sin levantar los microservicios.
// Los 3 microservicios apuntan al puerto 1 (cerrado), así una petición que pasa el filtro termina en 503.
// @SpringBootTest: levanta el gateway completo para la prueba; "properties" agrega la configuración de prueba.
@SpringBootTest(properties = {
        "jwt.secret=" + GatewayApplicationTests.CLAVE_PRUEBA,
        "usuarios.url=http://localhost:1",
        "cursos.url=http://localhost:1",
        "interacciones.url=http://localhost:1"
})
class GatewayApplicationTests {

    // Clave de PRUEBA, solo para estos tests. Nunca usarla en desarrollo ni producción.
    static final String CLAVE_PRUEBA = "clave-solo-para-tests-no-usar-en-produccion-0123456789";
    private static final String SESION_INVALIDA = "Sesión inválida o expirada, vuelve a iniciar sesión";

    // @Autowired: Spring inyecta el contexto del gateway ya creado.
    @Autowired
    private ApplicationContext contexto;

    private WebTestClient cliente;

    // @BeforeEach: se ejecuta antes de cada prueba; crea un cliente HTTP conectado al gateway.
    @BeforeEach
    void crearCliente() {
        cliente = WebTestClient.bindToApplicationContext(contexto).build();
    }

    // Crea un token firmado con la clave indicada y que vence en "segundos" (negativo = ya vencido).
    private String token(String clave, long segundos) {
        return Jwts.builder()
                .subject("1")
                .claim("rol", "CLIENTE")
                .expiration(Date.from(Instant.now().plusSeconds(segundos)))
                .signWith(Keys.hmacShaKeyFor(clave.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256)
                .compact();
    }

    // @Test: marca el método como una prueba.
    @Test
    void rutaProtegidaSinTokenResponde401() {
        cliente.delete().uri("/api/cursos/1").exchange()
                .expectStatus().isUnauthorized()
                .expectBody().jsonPath("$.mensaje").isEqualTo(SESION_INVALIDA).jsonPath("$.estado").isEqualTo(401);
    }

    @Test
    void headerXUsuarioIdFalsoSinTokenResponde401() {
        cliente.delete().uri("/api/cursos/1").header("X-Usuario-Id", "4").exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void tokenFirmadoConOtraClaveResponde401() {
        String alterado = token("otra-clave-distinta-de-la-real-0123456789-abcdef", 3600);
        cliente.delete().uri("/api/cursos/1").header("Authorization", "Bearer " + alterado).exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void tokenVencidoResponde401() {
        cliente.delete().uri("/api/cursos/1").header("Authorization", "Bearer " + token(CLAVE_PRUEBA, -60)).exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void tokenValidoPasaElFiltroYServicioApagadoResponde503() {
        cliente.post().uri("/api/inscripciones").header("Authorization", "Bearer " + token(CLAVE_PRUEBA, 3600))
                .header("Content-Type", "application/json").bodyValue("{\"cursoId\": 1}").exchange()
                .expectStatus().isEqualTo(503)
                .expectBody().jsonPath("$.mensaje").isEqualTo("El servicio de interacciones no está disponible");
    }

    @Test
    void getPublicoPasaSinToken() {
        cliente.get().uri("/api/cursos").exchange()
                .expectStatus().isEqualTo(503)
                .expectBody().jsonPath("$.mensaje").isEqualTo("El servicio de cursos no está disponible");
    }

    @Test
    void preguntasDeUnCursoVanAInteracciones() {
        cliente.get().uri("/api/cursos/1/preguntas").exchange()
                .expectStatus().isEqualTo(503)
                .expectBody().jsonPath("$.mensaje").isEqualTo("El servicio de interacciones no está disponible");
    }

    @Test
    void claveFaltanteOCortaImpideArrancar() {
        assertThrows(IllegalStateException.class, () -> new JwtService(""));
        assertThrows(IllegalStateException.class, () -> new JwtService("menos-de-32-caracteres"));
    }

    @Test
    void rutaInexistenteResponde404() {
        cliente.get().uri("/api/otra-cosa").exchange()
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.mensaje").isEqualTo("Ruta no encontrada");
    }
}
