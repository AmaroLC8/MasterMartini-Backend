package com.mastermartini.interacciones.dto;

import com.mastermartini.interacciones.model.EstadoSolicitud;
import com.mastermartini.interacciones.model.Solicitud;

import java.time.LocalDateTime;

// JSON de una solicitud que recibe la app. atendidaPor es null mientras nadie la atienda.
public record SolicitudResponse(
        Long id,
        Long usuarioId,
        String clienteNombre,
        String clienteCorreo,
        String clienteTelefono,
        Integer productoId,
        String productoNombre,
        String cantidad,
        String comuna,
        String comentario,
        EstadoSolicitud estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion,
        String atendidaPor
) {
    // Convierte la entidad en la respuesta.
    public static SolicitudResponse desdeEntidad(Solicitud s) {
        return new SolicitudResponse(
                s.getId(), s.getUsuarioId(), s.getClienteNombre(), s.getClienteCorreo(), s.getClienteTelefono(),
                s.getProductoId(), s.getProductoNombre(), s.getCantidad(), s.getComuna(), s.getComentario(),
                s.getEstado(), s.getFechaCreacion(), s.getFechaActualizacion(), s.getAtendidaPor());
    }
}
