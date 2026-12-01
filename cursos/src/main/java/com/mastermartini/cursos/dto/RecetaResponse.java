package com.mastermartini.cursos.dto;

import com.mastermartini.cursos.model.Receta;

import java.util.List;

// JSON de una receta que recibe la app: los campos del modelo Curso.kt de la app más soloPlanPro y bloqueada.
// soloPlanPro: la receta es exclusiva del Plan Pro.
// bloqueada: quien la pide no tiene acceso, así que llega sin pasos, ingredientes ni video.
public record RecetaResponse(
        Long id,
        String titulo,
        String insumo,
        String chef,
        String duracion,
        List<String> pasos,
        String categoria,
        String descripcion,
        List<String> ingredientes,
        String rendimiento,
        String dificultad,
        boolean esVegano,
        String videoUrl,
        String imagenUrl,
        boolean soloPlanPro,
        boolean bloqueada
) {
    // Convierte la entidad en la respuesta completa; las listas se copian dentro de la transacción (son LAZY).
    public static RecetaResponse desdeEntidad(Receta r) {
        return new RecetaResponse(
                r.getId(),
                r.getTitulo(),
                r.getInsumo(),
                r.getChef(),
                r.getDuracion(),
                List.copyOf(r.getPasos()),
                r.getCategoria(),
                r.getDescripcion(),
                List.copyOf(r.getIngredientes()),
                r.getRendimiento(),
                r.getDificultad(),
                r.isEsVegano(),
                r.getVideoUrl(),
                r.getImagenUrl(),
                r.isSoloPlanPro(),
                false
        );
    }

    // Versión bloqueada: sin pasos, ingredientes ni video, y bloqueada = true.
    public static RecetaResponse bloqueadaDesdeEntidad(Receta r) {
        return new RecetaResponse(
                r.getId(),
                r.getTitulo(),
                r.getInsumo(),
                r.getChef(),
                r.getDuracion(),
                List.of(),
                r.getCategoria(),
                r.getDescripcion(),
                List.of(),
                r.getRendimiento(),
                r.getDificultad(),
                r.isEsVegano(),
                null,
                r.getImagenUrl(),
                true,
                true
        );
    }
}
