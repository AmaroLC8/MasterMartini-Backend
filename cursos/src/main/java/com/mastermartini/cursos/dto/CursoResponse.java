package com.mastermartini.cursos.dto;

import com.mastermartini.cursos.model.Curso;

import java.util.ArrayList;
import java.util.List;

// Datos completos de un curso que se envían a la app en formato JSON.
// Los nombres de los campos son EXACTAMENTE los que lee la app (modelo Capacitacion), no se deben cambiar.
// Es un "record": una clase inmutable cuyos campos se convierten en las claves del JSON.
public record CursoResponse(
        Long id,
        String titulo,
        String descripcion,
        String categoria,
        String nivel,
        boolean esGratis,
        Long instructorId,
        String instructor,
        String duracionTotal,
        String insumoPrincipal,
        String videoResumenUrl,
        boolean esVegano,
        List<String> loQueLograras,
        List<String> incluye,
        List<ModuloDto> modulos,
        boolean contenidoBloqueado // true: curso Plan Pro sin acceso, solo la lección 0-0 trae video
) {
    // Convierte la entidad Curso en la respuesta completa, con todos los videos (al crear o editar).
    public static CursoResponse desdeEntidad(Curso c) {
        return desdeEntidad(c, true);
    }

    // Convierte la entidad Curso en la respuesta que ve la app.
    // Las listas se copian a listas normales: así se leen todas de la base de datos aquí mismo,
    // dentro de la transacción del servicio (las listas son LAZY).
    // Si el curso no es gratis y no hay acceso Plan Pro quita los videos de las
    // lecciones, salvo la primera del primer módulo (muestra gratis). Títulos y video resumen se mantienen.
    public static CursoResponse desdeEntidad(Curso c, boolean accesoPlanPro) {
        boolean bloqueado = !c.isEsGratis() && !accesoPlanPro;
        List<ModuloDto> modulos = new ArrayList<>();
        for (int i = 0; i < c.getModulos().size(); i++) {
            ModuloDto modulo = ModuloDto.desdeEntidad(c.getModulos().get(i));
            modulos.add(bloqueado ? modulo.sinVideos(i == 0) : modulo);
        }
        return new CursoResponse(
                c.getId(),
                c.getTitulo(),
                c.getDescripcion(),
                c.getCategoria(),
                c.getNivel(),
                c.isEsGratis(),
                c.getInstructorId(),
                c.getInstructor(),
                c.getDuracionTotal(),
                c.getInsumoPrincipal(),
                c.getVideoResumenUrl(),
                c.isEsVegano(),
                List.copyOf(c.getLoQueLograras()),
                List.copyOf(c.getIncluye()),
                modulos,
                bloqueado
        );
    }
}
