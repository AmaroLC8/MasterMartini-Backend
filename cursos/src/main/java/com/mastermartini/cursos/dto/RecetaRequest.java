package com.mastermartini.cursos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

// Datos para crear (POST) o editar (PUT) una receta: los de RecetaResponse sin "id" (lo genera MySQL).
// @NotBlank: texto obligatorio. @NotEmpty: lista con al menos 1 elemento. @Pattern: debe ser una de las opciones.
public record RecetaRequest(
        @NotBlank(message = "El título es obligatorio")
        String titulo,

        @NotBlank(message = "El insumo es obligatorio")
        String insumo,

        @NotBlank(message = "El chef es obligatorio")
        String chef,

        @NotBlank(message = "La duración es obligatoria")
        String duracion,

        @NotEmpty(message = "La receta debe tener al menos 1 paso")
        List<String> pasos,

        @NotBlank(message = "La categoría es obligatoria")
        @Pattern(regexp = "Chocolatería|Pastelería|Panadería|Heladería|Decoración|Cocina",
                message = "La categoría debe ser Chocolatería, Pastelería, Panadería, Heladería, Decoración o Cocina")
        String categoria,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotEmpty(message = "La receta debe tener al menos 1 ingrediente")
        List<String> ingredientes,

        @NotBlank(message = "El rendimiento es obligatorio")
        String rendimiento,

        @NotBlank(message = "La dificultad es obligatoria")
        @Pattern(regexp = "Fácil|Media|Avanzada", message = "La dificultad debe ser Fácil, Media o Avanzada")
        String dificultad,

        // Si no viene en el JSON queda en false.
        boolean esVegano,

        // Opcionales: pueden venir en null.
        String videoUrl,
        String imagenUrl,

        // Opcional: true = receta exclusiva del Plan Pro (al crear, si no viene queda en false; al editar, no cambia).
        Boolean soloPlanPro
) {}
