package com.mastermartini.usuarios.dto;

import java.util.List;

// Datos de la encuesta de bienvenida (PUT /api/usuarios/{id}/encuesta).
public record EncuestaRequest(
        List<String> intereses,
        String nivel,
        String ubicacion
) {}
