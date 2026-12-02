package com.mastermartini.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Define a qué microservicio se reenvía cada ruta. El gateway prueba las rutas en orden (order 1, 2, 3...)
// y usa la primera que coincide. La ruta guarda el nombre del servicio en "servicio" para el mensaje 503.
// @Configuration: indica que la clase define objetos (beans) que Spring debe crear al iniciar.
@Configuration
public class RutasConfig {

    // Clave de metadata donde cada ruta guarda el nombre de su microservicio (la lee GlobalErrorHandler).
    public static final String SERVICIO = "servicio";

    // Crea la tabla de rutas del gateway.
    // @Bean: el objeto que retorna este método queda registrado en Spring (el gateway lo usa para enrutar).
    // @Value: lee la dirección de cada microservicio de application.properties.
    @Bean
    public RouteLocator rutas(RouteLocatorBuilder builder,
                              @Value("${usuarios.url}") String usuariosUrl,
                              @Value("${cursos.url}") String cursosUrl,
                              @Value("${interacciones.url}") String interaccionesUrl) {
        return builder.routes()
                // 1) Va primero porque es más específica que /api/cursos/**: las preguntas viven en interacciones.
                //    "*" equivale a un solo tramo de la ruta (el id del curso).
                .route("interacciones-preguntas-curso", r -> r.order(1)
                        .path("/api/cursos/*/preguntas")
                        .metadata(SERVICIO, "interacciones")
                        .uri(interaccionesUrl))
                // 2) Usuarios: registro, login, perfiles, roles y Plan Pro.
                .route("usuarios", r -> r.order(2)
                        .path("/api/usuarios/**")
                        .metadata(SERVICIO, "usuarios")
                        .uri(usuariosUrl))
                // 3) Catálogo: cursos, recetas y productos.
                .route("cursos", r -> r.order(3)
                        .path("/api/cursos/**", "/api/recetas/**", "/api/productos/**")
                        .metadata(SERVICIO, "cursos")
                        .uri(cursosUrl))
                // 4) Inscripciones, progreso, gestión de preguntas y solicitudes de cotización (todas protegidas).
                .route("interacciones", r -> r.order(4)
                        .path("/api/inscripciones/**", "/api/preguntas/**", "/api/solicitudes/**")
                        .metadata(SERVICIO, "interacciones")
                        .uri(interaccionesUrl))
                .build();
    }
}
