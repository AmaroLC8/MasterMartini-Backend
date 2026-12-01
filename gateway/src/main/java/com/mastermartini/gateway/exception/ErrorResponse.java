package com.mastermartini.gateway.exception;

// Formato JSON de los errores del gateway: {"mensaje": "...", "estado": 401}.
// Es el mismo formato que usan los 3 microservicios, así la app los lee igual.
public record ErrorResponse(
        String mensaje,
        int estado
) {}
