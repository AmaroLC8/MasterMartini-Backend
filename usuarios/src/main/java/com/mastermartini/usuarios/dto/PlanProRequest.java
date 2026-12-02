package com.mastermartini.usuarios.dto;

import com.mastermartini.usuarios.model.PlanProMotivo;
import jakarta.validation.constraints.NotNull;

// Datos para activar o quitar el Plan Pro (PUT /api/usuarios/{id}/plan-pro).
// Activar: {"activo": true, "meses": 3, "motivo": "COMPRAS"}. Quitar: {"activo": false}.
// Se usan Boolean e Integer (con mayúscula) para poder detectar cuando el campo no viene.
// @NotNull: el campo es obligatorio (no puede venir nulo).
public record PlanProRequest(
        @NotNull(message = "Debes indicar si el Plan Pro queda activo (true/false)")
        Boolean activo,
        Integer meses, // 1, 3 o 12; solo se usa al activar
        PlanProMotivo motivo // COMPRAS o PAGO; si no viene, COMPRAS
) {}
