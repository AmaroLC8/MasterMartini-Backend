package com.mastermartini.usuarios.dto;

import com.mastermartini.usuarios.model.PlanProMotivo;
import com.mastermartini.usuarios.model.Rol;
import com.mastermartini.usuarios.model.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Datos del usuario que se devuelven a la app en formato JSON.
// No incluye la contraseña ni el código de recuperación, que nunca deben salir del servidor.
public record UsuarioResponse(
        Long id,
        String nombre,
        String nombreNegocio,
        String rut,
        String correo,
        String telefono,
        String rubro,
        String personasNegocio,
        Rol rol,
        boolean planPro, // true si el Plan Pro sigue vigente hoy
        LocalDate planProHasta, // Último día del plan, ej: "2027-03-02" (null = sin plan)
        String planProActivadoPor, // Nombre del vendedor que lo activó
        PlanProMotivo planProMotivo, // COMPRAS o PAGO
        List<String> encuestaIntereses,
        String encuestaNivel,
        String encuestaUbicacion,
        LocalDateTime privacidadAceptadaEn // Cuándo aceptó la política de privacidad (null en cuentas antiguas)
) {
    // Convierte la entidad de la base de datos (Usuario) en la respuesta que ve la app.
    public static UsuarioResponse desdeEntidad(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getNombreNegocio(),
                u.getRut(),
                u.getCorreo(),
                u.getTelefono(),
                u.getRubro(),
                u.getPersonasNegocio(),
                u.getRol(),
                u.tienePlanProVigente(),
                u.getPlanProHasta(),
                u.getPlanProActivadoPor(),
                u.getPlanProMotivo(),
                u.getEncuestaIntereses() == null ? List.of() : List.copyOf(u.getEncuestaIntereses()),
                u.getEncuestaNivel(),
                u.getEncuestaUbicacion(),
                u.getPrivacidadAceptadaEn()
        );
    }
}
