package com.mastermartini.usuarios.dto;

import com.mastermartini.usuarios.model.Rol;
import com.mastermartini.usuarios.model.Usuario;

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
        boolean planPro,
        List<String> encuestaIntereses,
        String encuestaNivel,
        String encuestaUbicacion,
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
                u.isPlanPro(),
                u.getEncuestaIntereses() == null ? List.of() : List.copyOf(u.getEncuestaIntereses()),
                u.getEncuestaNivel(),
                u.getEncuestaUbicacion(),
                token
        );
    }
}
