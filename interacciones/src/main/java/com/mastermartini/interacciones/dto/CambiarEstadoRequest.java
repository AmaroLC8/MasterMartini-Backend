package com.mastermartini.interacciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Body de PUT /api/solicitudes/{id}/estado, ej. {"estado": "CONTACTADO"}.
// @NotBlank: obligatorio. @Pattern: solo acepta uno de los 3 estados.
public record CambiarEstadoRequest(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "NUEVA|CONTACTADO|CERRADA", message = "El estado debe ser NUEVA, CONTACTADO o CERRADA")
        String estado
) {}
