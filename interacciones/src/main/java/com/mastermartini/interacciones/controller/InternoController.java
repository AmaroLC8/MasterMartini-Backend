package com.mastermartini.interacciones.controller;

import com.mastermartini.interacciones.service.DatosUsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Endpoints INTERNOS (/internal/...): solo los llama otro microservicio (usuarios), nunca la app.
// El gateway no tiene ruta para /internal/**, así que desde afuera responden 404.
// @RestController: atiende HTTP y responde JSON. @RequestMapping: ruta base.
@RestController
@RequestMapping("/internal/usuarios")
public class InternoController {

    private final DatosUsuarioService datosUsuarioService;

    // Spring entrega el servicio por el constructor.
    public InternoController(DatosUsuarioService datosUsuarioService) {
        this.datosUsuarioService = datosUsuarioService;
    }

    // Borra inscripciones, preguntas y solicitudes de un usuario (al eliminar su cuenta) y responde 204.
    // @DeleteMapping: atiende DELETE. @PathVariable: toma {usuarioId} de la URL.
    @DeleteMapping("/{usuarioId}")
    public ResponseEntity<Void> eliminarDatos(@PathVariable Long usuarioId) {
        datosUsuarioService.eliminarDatos(usuarioId);
        return ResponseEntity.noContent().build();
    }
}
