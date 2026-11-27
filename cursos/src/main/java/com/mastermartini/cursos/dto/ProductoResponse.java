package com.mastermartini.cursos.dto;

import com.mastermartini.cursos.model.Producto;

import java.util.List;

// JSON de un producto que recibe la app; los campos son EXACTAMENTE los del modelo Producto.kt de la app.
public record ProductoResponse(
        Long id,
        String nombre,
        String linea,
        String descripcion,
        List<String> usos,
        boolean esVegano,
        String imagenUrl
) {
    // Convierte la entidad en la respuesta; la lista se copia dentro de la transacción (es LAZY).
    public static ProductoResponse desdeEntidad(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getLinea(),
                p.getDescripcion(),
                List.copyOf(p.getUsos()),
                p.isEsVegano(),
                p.getImagenUrl()
        );
    }
}
