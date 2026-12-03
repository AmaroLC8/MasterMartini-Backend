package com.mastermartini.interacciones.dto;

import java.util.List;

// Indicadores de inscripciones y preguntas para el panel (GET /api/inscripciones/indicadores).
public record IndicadoresInscripcionesResponse(
        long totalInscripciones, // Todas las inscripciones
        long cursosCompletados, // Inscripciones con todas las lecciones del curso marcadas
        List<CursoIndicador> porCurso, // Detalle por curso, el de más inscritos primero
        long preguntasSinResponder // Preguntas que aún no tienen respuesta
) {
    // Inscritos y completados de un curso.
    public record CursoIndicador(Long cursoId, String titulo, long inscritos, long completados) {}
}
