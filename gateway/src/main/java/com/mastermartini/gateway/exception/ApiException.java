package com.mastermartini.gateway.exception;

import org.springframework.http.HttpStatus;

// Error con mensaje y código HTTP (por ejemplo 401 "Sesión inválida..."), igual que en los microservicios.
// GlobalErrorHandler la convierte en JSON. Extiende RuntimeException para no declararla con "throws".
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    // Código HTTP que se enviará en la respuesta.
    public HttpStatus getStatus() {
        return status;
    }
}
