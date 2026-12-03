package com.mastermartini.interacciones.dto;

import java.util.List;
import java.util.Map;

// Indicadores de solicitudes de cotización para el panel (GET /api/solicitudes/indicadores).
public record IndicadoresSolicitudesResponse(
        Map<String, Long> porEstado, // {"NUEVA": n, "CONTACTADO": n, "CERRADA": n}
        long ultimos30Dias, // Solicitudes creadas en los últimos 30 días
        List<ProductoCotizado> productosMasCotizados // Top 5, el más cotizado primero
) {
    // Un producto y cuántas solicitudes lo pidieron.
    public record ProductoCotizado(String producto, long cantidad) {}
}
