package com.mastermartini.usuarios.model;

// Motivo por el que se activó el Plan Pro (se guarda como texto "COMPRAS" o "PAGO").
public enum PlanProMotivo {
    COMPRAS("incluido por compras de insumos"),
    PAGO("pagado $9.990 al mes");

    private final String descripcion; // Texto legible del motivo

    PlanProMotivo(String descripcion) {
        this.descripcion = descripcion;
    }

    // Devuelve el texto legible del motivo.
    public String getDescripcion() { return descripcion; }
}
