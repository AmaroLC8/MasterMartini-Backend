package com.mastermartini.interacciones.controller;

import com.mastermartini.interacciones.dto.CambiarEstadoRequest;
import com.mastermartini.interacciones.dto.IndicadoresSolicitudesResponse;
import com.mastermartini.interacciones.dto.SolicitudRequest;
import com.mastermartini.interacciones.dto.SolicitudResponse;
import com.mastermartini.interacciones.model.EstadoSolicitud;
import com.mastermartini.interacciones.service.SolicitudService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints de solicitudes de cotización (/api/solicitudes); delega todo en SolicitudService.
// @RestController: atiende HTTP y responde JSON. @RequestMapping: ruta base.
// @CrossOrigin: permite llamadas desde otros orígenes.
@RestController
@RequestMapping("/api/solicitudes")
@CrossOrigin(origins = "*")
public class SolicitudController {

    private final SolicitudService solicitudService;

    // Spring entrega el servicio por el constructor.
    public SolicitudController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    // Crea una solicitud del usuario del token y responde 201.
    // @PostMapping: POST. @Valid: valida el body (400 si falla). @RequestBody: JSON -> objeto.
    // @RequestHeader: lee X-Usuario-Id, que pone el gateway.
    @PostMapping
    public ResponseEntity<SolicitudResponse> crear(
            @Valid @RequestBody SolicitudRequest req,
            @RequestHeader("X-Usuario-Id") Long solicitanteId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitudService.crear(req, solicitanteId));
    }

    // Indicadores para el panel (VENTAS y ADMINISTRADOR). Ruta fija, va antes de las rutas con {id}.
    // @GetMapping: GET.
    @GetMapping("/indicadores")
    public ResponseEntity<IndicadoresSolicitudesResponse> indicadores(@RequestHeader("X-Usuario-Id") Long solicitanteId) {
        return ResponseEntity.ok(solicitudService.indicadores(solicitanteId));
    }

    // Solicitudes del usuario, la más nueva primero.
    @GetMapping("/mias")
    public ResponseEntity<List<SolicitudResponse>> listarMias(@RequestHeader("X-Usuario-Id") Long solicitanteId) {
        return ResponseEntity.ok(solicitudService.listarMias(solicitanteId));
    }

    // Lista todas (o las de un estado) para VENTAS y ADMINISTRADOR.
    // @RequestParam(required = false): ?estado=NUEVA es opcional; un valor inválido responde 400.
    @GetMapping
    public ResponseEntity<List<SolicitudResponse>> listar(
            @RequestParam(required = false) EstadoSolicitud estado,
            @RequestHeader("X-Usuario-Id") Long solicitanteId) {
        return ResponseEntity.ok(solicitudService.listar(estado, solicitanteId));
    }

    // Cambia el estado, body {"estado": "CONTACTADO"} (VENTAS y ADMINISTRADOR).
    // @PutMapping: PUT. @PathVariable: toma {id} de la URL.
    @PutMapping("/{id}/estado")
    public ResponseEntity<SolicitudResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest req,
            @RequestHeader("X-Usuario-Id") Long solicitanteId) {
        return ResponseEntity.ok(solicitudService.cambiarEstado(id, req, solicitanteId));
    }
}
