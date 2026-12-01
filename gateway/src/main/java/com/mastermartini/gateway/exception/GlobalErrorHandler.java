package com.mastermartini.gateway.exception;

import com.mastermartini.gateway.config.RutasConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.net.ConnectException;
import java.net.UnknownHostException;

// Manejador de errores del gateway: convierte cualquier error en JSON {"mensaje", "estado"},
// el mismo formato que los microservicios. Casos:
// - ApiException (401 del filtro de seguridad)      -> su código y mensaje.
// - Microservicio apagado o inalcanzable           -> 503 "El servicio de X no está disponible".
// - Ruta que no existe en el gateway               -> 404 "Ruta no encontrada".
// - Cualquier otro error                           -> su código, o 500.
// Los errores que responde un microservicio (400, 403, 404...) NO pasan por aquí: llegan a la app tal cual.
// @Component: registra la clase en Spring. Al ser WebExceptionHandler, WebFlux le entrega los errores.
// @Order(-2): se ejecuta antes que el manejador de errores por defecto de Spring Boot (que tiene -1).
@Component
@Order(-2)
public class GlobalErrorHandler implements WebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalErrorHandler.class);

    // Convierte objetos Java a JSON (lo crea Spring Boot).
    private final JsonMapper jsonMapper;

    public GlobalErrorHandler(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    // Decide el código y el mensaje según el error y escribe la respuesta JSON.
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        if (response.isCommitted()) {
            return Mono.error(ex); // La respuesta ya empezó a enviarse; no se puede cambiar
        }

        HttpStatusCode estado;
        String mensaje;
        if (ex instanceof ApiException api) {
            estado = api.getStatus();
            mensaje = api.getMessage();
        } else if (esServicioCaido(ex)) {
            estado = HttpStatus.SERVICE_UNAVAILABLE;
            mensaje = "El servicio de " + nombreServicio(exchange) + " no está disponible";
        } else if (ex instanceof ResponseStatusException rse && rse.getStatusCode().value() == 404) {
            estado = rse.getStatusCode();
            mensaje = "Ruta no encontrada";
        } else if (ex instanceof ResponseStatusException rse) {
            estado = rse.getStatusCode();
            mensaje = "No se pudo procesar la solicitud";
        } else {
            log.error("Error inesperado en el gateway", ex);
            estado = HttpStatus.INTERNAL_SERVER_ERROR;
            mensaje = "Error interno del servidor";
        }

        byte[] json = jsonMapper.writeValueAsBytes(new ErrorResponse(mensaje, estado.value()));
        response.setStatusCode(estado);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(json)));
    }

    // true si el microservicio de destino no respondió a la conexión (apagado, puerto cerrado o nombre inexistente).
    // Se revisa toda la cadena de causas porque Netty envuelve el error original.
    private boolean esServicioCaido(Throwable ex) {
        for (Throwable causa = ex; causa != null; causa = causa.getCause()) {
            if (causa instanceof ConnectException || causa instanceof UnknownHostException) {
                return true;
            }
        }
        return false;
    }

    // Nombre del microservicio de la ruta que se estaba usando (definido en RutasConfig).
    private String nombreServicio(ServerWebExchange exchange) {
        Route ruta = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        if (ruta != null && ruta.getMetadata().get(RutasConfig.SERVICIO) != null) {
            return ruta.getMetadata().get(RutasConfig.SERVICIO).toString();
        }
        return "destino";
    }
}
