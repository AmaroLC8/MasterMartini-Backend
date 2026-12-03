package com.mastermartini.usuarios.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

// COMUNICACIÓN ENTRE MICROSERVICIOS (usuarios -> interacciones).
// Al eliminar una cuenta, interacciones debe borrar los datos que guarda de esa persona
// (inscripciones, preguntas y solicitudes de cotización). Se llama directo a interacciones, sin pasar por el gateway:
//         usuarios --(DELETE /internal/usuarios/5)--> interacciones --> 204
// @Component: registra la clase en Spring para poder inyectarla en UsuarioService.
@Component
public class InteraccionesClient {

    // RestClient es el cliente HTTP de Spring: arma y envía peticiones a otra API.
    private final RestClient restClient;

    // @Value: lee interacciones.url de application.properties (por defecto http://localhost:9093).
    public InteraccionesClient(@Value("${interacciones.url}") String urlBase) {
        this.restClient = RestClient.create(urlBase);
    }

    // Pide a interacciones borrar los datos del usuario. true si respondió OK; false si está apagado o falló.
    public boolean eliminarDatosUsuario(Long usuarioId) {
        try {
            restClient.delete()
                    .uri("/internal/usuarios/{id}", usuarioId) // DELETE {interacciones.url}/internal/usuarios/{id}
                    .retrieve()                                 // Lanza excepción si responde 4xx o 5xx
                    .toBodilessEntity();                        // La respuesta (204) no trae cuerpo
            return true;
        } catch (RestClientException ex) {
            return false; // Conexión rechazada, tiempo agotado o error: no se pudo limpiar
        }
    }
}
