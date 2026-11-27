package com.mastermartini.cursos.dto;

import com.mastermartini.cursos.model.Receta;

import java.util.List;

// JSON de una receta que recibe la app; los campos son EXACTAMENTE los del modelo Curso.kt de la app.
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
        String imagenUrl
) {
    // Convierte la entidad en la respuesta; las listas se copian dentro de la transacción (son LAZY).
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
                r.getImagenUrl()
        );
    }
}
