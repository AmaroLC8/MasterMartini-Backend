package com.mastermartini.usuarios.dto;

import com.mastermartini.usuarios.model.Rol;
import com.mastermartini.usuarios.model.Usuario;

// Respuesta de login y registro: los mismos campos que UsuarioResponse más el "token" JWT.
// La app guarda el token y lo envía en cada petición protegida como "Authorization: Bearer <token>".
public record SesionResponse(
        Long id,
        String nombre,
        String rut,
        String correo,
        String telefono,
        String rubro,
        String personasNegocio,
        Rol rol,
        boolean planPro,
        String token
) {
    // Arma la respuesta a partir de la entidad Usuario y del token ya generado.
    public static SesionResponse desdeEntidad(Usuario u, String token) {
        return new SesionResponse(
                u.getId(),
                u.getNombre(),
                u.getRut(),
                u.getCorreo(),
                u.getTelefono(),
                u.getRubro(),
                u.getPersonasNegocio(),
                u.getRol(),
                u.isPlanPro(),
                token
        );
    }
}
