package com.mastermartini.interacciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Body de POST /api/solicitudes. Los datos del cliente NO vienen aquí: se piden a usuarios.
// @NotBlank: obligatorio y no vacío. @Size(max): largo máximo.
public record SolicitudRequest(
        Integer productoId, // Opcional

        @NotBlank(message = "El producto es obligatorio")
        @Size(max = 255, message = "El producto puede tener como máximo 255 caracteres")
        String productoNombre,

        @NotBlank(message = "La cantidad es obligatoria")
        @Size(max = 100, message = "La cantidad puede tener como máximo 100 caracteres")
        String cantidad,

        @NotBlank(message = "La comuna es obligatoria")
        @Size(max = 100, message = "La comuna puede tener como máximo 100 caracteres")
        String comuna,

        @Size(max = 500, message = "El comentario puede tener como máximo 500 caracteres")
        String comentario // Opcional
) {}
