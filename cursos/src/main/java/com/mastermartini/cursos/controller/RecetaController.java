package com.mastermartini.cursos.controller;

import com.mastermartini.cursos.dto.RecetaRequest;
import com.mastermartini.cursos.dto.RecetaResponse;
import com.mastermartini.cursos.service.RecetaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints de las recetas bajo /api/recetas; la lógica está en RecetaService.
// @RestController: atiende HTTP y responde JSON. @RequestMapping: ruta base. @CrossOrigin: permite llamadas de otros orígenes.
@RestController
@RequestMapping("/api/recetas")
@CrossOrigin(origins = "*")
public class RecetaController {

    private final RecetaService recetaService;

    // Spring entrega el servicio por el constructor.
    public RecetaController(RecetaService recetaService) {
        this.recetaService = recetaService;
    }

    // Lista todas las recetas (público). @GetMapping: atiende GET.
    // @RequestHeader(required = false): X-Usuario-Id es opcional; sin él se responde como anónimo.
    @GetMapping
    public ResponseEntity<List<RecetaResponse>> listar(
            @RequestHeader(value = "X-Usuario-Id", required = false) Long solicitanteId) {
        return ResponseEntity.ok(recetaService.listar(solicitanteId));
    }

    // Devuelve una receta (público, 404 si no existe). @PathVariable: toma {id} de la URL.
    @GetMapping("/{id}")
    public ResponseEntity<RecetaResponse> obtenerPorId(
            @PathVariable Long id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Long solicitanteId) {
        return ResponseEntity.ok(recetaService.obtenerPorId(id, solicitanteId));
    }

    // Crea una receta (solo ADMINISTRADOR) y responde 201.
    // @PostMapping: atiende POST. @Valid: valida RecetaRequest (400 si falla). @RequestBody: JSON a objeto.
    // @RequestHeader: lee X-Usuario-Id, el usuario que hace la petición.
    @PostMapping
    public ResponseEntity<RecetaResponse> crear(
            @Valid @RequestBody RecetaRequest req,
            @RequestHeader("X-Usuario-Id") Long solicitanteId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recetaService.crear(req, solicitanteId));
    }

    // Edita una receta (solo ADMINISTRADOR) y responde 200. @PutMapping: atiende PUT.
    @PutMapping("/{id}")
    public ResponseEntity<RecetaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RecetaRequest req,
            @RequestHeader("X-Usuario-Id") Long solicitanteId) {
        return ResponseEntity.ok(recetaService.actualizar(id, req, solicitanteId));
    }

    // Borra una receta (solo ADMINISTRADOR) y responde 204 sin cuerpo. @DeleteMapping: atiende DELETE.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @RequestHeader("X-Usuario-Id") Long solicitanteId) {
        recetaService.eliminar(id, solicitanteId);
        return ResponseEntity.noContent().build();
    }
}
