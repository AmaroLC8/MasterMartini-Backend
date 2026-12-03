package com.mastermartini.usuarios.dto;

import com.mastermartini.usuarios.model.PlanProMotivo;
import com.mastermartini.usuarios.model.Rol;
import com.mastermartini.usuarios.model.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Respuesta de login y registro: los mismos campos que UsuarioResponse más el "token" JWT.
// La app guarda el token y lo envía en cada petición protegida como "Authorization: Bearer <token>".
public record SesionResponse(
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
        LocalDateTime privacidadAceptadaEn, // Cuándo aceptó la política de privacidad
        String token
) {
    // Arma la respuesta a partir de la entidad Usuario y del token ya generado.
    public static SesionResponse desdeEntidad(Usuario u, String token) {
        return new SesionResponse(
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
                u.getPrivacidadAceptadaEn(),
                token
        );
    }
}
