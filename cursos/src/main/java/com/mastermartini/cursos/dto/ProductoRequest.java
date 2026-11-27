package com.mastermartini.cursos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

// Datos para crear (POST) o editar (PUT) un producto: los de ProductoResponse sin "id" (lo genera MySQL).
// @NotBlank: texto obligatorio. @NotEmpty: lista con al menos 1 elemento. @Pattern: debe ser una de las opciones.
public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        // Las mismas líneas que filtra la app (ProductoRepository.obtenerLineas).
        @NotBlank(message = "La línea es obligatoria")
        @Pattern(regexp = "Margarinas|Mantecas|Cremas vegetales|Chocolates y coberturas|Pastelería instantánea|Fritura",
                message = "La línea debe ser Margarinas, Mantecas, Cremas vegetales, Chocolates y coberturas, Pastelería instantánea o Fritura")
        String linea,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotEmpty(message = "El producto debe tener al menos 1 uso")
        List<String> usos,

        // Si no viene en el JSON queda en false.
        boolean esVegano,

        // Opcional: puede venir en null.
        String imagenUrl
) {}
