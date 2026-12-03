package com.mastermartini.usuarios.dto;

import java.util.Map;

// Indicadores de clientes y Plan Pro para el panel de ADMINISTRADOR y VENTAS (GET /api/usuarios/indicadores).
public record IndicadoresUsuariosResponse(
        long totalClientes, // Usuarios con rol CLIENTE
        long clientesNuevos30Dias, // Clientes registrados en los últimos 30 días (los antiguos sin fecha no cuentan)
        Map<String, Long> clientesPorRubro, // Ej: {"Panadería": 3}
        long planesProActivos, // Usuarios con Plan Pro vigente hoy
        long planesProPorVencer, // Vigentes que vencen en 7 días o menos
        Map<String, Long> planesProPorMotivo // Vigentes por motivo: {"COMPRAS": n, "PAGO": n}
) {}
