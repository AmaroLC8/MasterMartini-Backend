package com.mastermartini.cursos.controller;

import com.mastermartini.cursos.dto.ProductoRequest;
import com.mastermartini.cursos.dto.ProductoResponse;
import com.mastermartini.cursos.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Endpoints de los productos bajo /api/productos; la lógica está en ProductoService.
// @RestController: atiende HTTP y responde JSON. @RequestMapping: ruta base. @CrossOrigin: permite llamadas de otros orígenes.
@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    private final ProductoService productoService;

    // Spring entrega el servicio por el constructor.
    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // Lista todos los productos (público). @GetMapping: atiende GET.
    @GetMapping
    public ResponseEntity<List<ProductoResponse>> listar() {
        return ResponseEntity.ok(productoService.listar());
    }

    // Devuelve un producto (público, 404 si no existe). @PathVariable: toma {id} de la URL.
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    // Crea un producto (solo ADMINISTRADOR) y responde 201.
    // @PostMapping: atiende POST. @Valid: valida ProductoRequest (400 si falla). @RequestBody: JSON a objeto.
    // @RequestHeader: lee X-Usuario-Id, el usuario que hace la petición.
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(
            @Valid @RequestBody ProductoRequest req,
            @RequestHeader("X-Usuario-Id") Long solicitanteId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(req, solicitanteId));
    }

    // Edita un producto (solo ADMINISTRADOR) y responde 200. @PutMapping: atiende PUT.
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest req,
            @RequestHeader("X-Usuario-Id") Long solicitanteId) {
        return ResponseEntity.ok(productoService.actualizar(id, req, solicitanteId));
    }

    // Borra un producto (solo ADMINISTRADOR) y responde 204 sin cuerpo. @DeleteMapping: atiende DELETE.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @RequestHeader("X-Usuario-Id") Long solicitanteId) {
        productoService.eliminar(id, solicitanteId);
        return ResponseEntity.noContent().build();
    }
}
