package com.mastermartini.cursos.service;

import com.mastermartini.cursos.client.UsuariosClient;
import com.mastermartini.cursos.dto.RecetaRequest;
import com.mastermartini.cursos.dto.RecetaResponse;
import com.mastermartini.cursos.exception.ApiException;
import com.mastermartini.cursos.model.Receta;
import com.mastermartini.cursos.repository.RecetaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de las recetas: ver es público; crear, editar y borrar es solo para ADMINISTRADOR.
// @Service: componente de lógica de negocio que Spring crea e inyecta en RecetaController.
@Service
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final UsuariosClient usuariosClient;

    // Spring entrega el repositorio y el cliente de usuarios por el constructor.
    public RecetaService(RecetaRepository recetaRepository, UsuariosClient usuariosClient) {
        this.recetaRepository = recetaRepository;
        this.usuariosClient = usuariosClient;
    }

    // Lista todas las recetas ordenadas por id.
    // @Transactional(readOnly = true): transacción de solo lectura, para poder leer las listas LAZY al armar el DTO.
    @Transactional(readOnly = true)
    public List<RecetaResponse> listar() {
        return recetaRepository.findAll(Sort.by("id")).stream().map(RecetaResponse::desdeEntidad).toList();
    }

    // Devuelve una receta o 404 si no existe.
    @Transactional(readOnly = true)
    public RecetaResponse obtenerPorId(Long id) {
        return RecetaResponse.desdeEntidad(buscarReceta(id));
    }

    // Crea una receta (solo ADMINISTRADOR).
    // @Transactional: si algo falla no se guarda nada.
    @Transactional
    public RecetaResponse crear(RecetaRequest req, Long solicitanteId) {
        validarAdmin(solicitanteId);
        Receta nueva = new Receta(req.titulo(), req.insumo(), req.chef(), req.duracion(), req.pasos(),
                req.categoria(), req.descripcion(), req.ingredientes(), req.rendimiento(),
                req.dificultad(), req.esVegano(), req.videoUrl(), req.imagenUrl());
        return RecetaResponse.desdeEntidad(recetaRepository.save(nueva));
    }

    // Reemplaza todos los datos de una receta (solo ADMINISTRADOR).
    @Transactional
    public RecetaResponse actualizar(Long id, RecetaRequest req, Long solicitanteId) {
        validarAdmin(solicitanteId);
        Receta receta = buscarReceta(id);
        receta.setTitulo(req.titulo());
        receta.setInsumo(req.insumo());
        receta.setChef(req.chef());
        receta.setDuracion(req.duracion());
        receta.setCategoria(req.categoria());
        receta.setDescripcion(req.descripcion());
        receta.setRendimiento(req.rendimiento());
        receta.setDificultad(req.dificultad());
        receta.setEsVegano(req.esVegano());
        receta.setVideoUrl(req.videoUrl());
        receta.setImagenUrl(req.imagenUrl());
        // Las listas se vacían y se vuelven a llenar (la misma lista, como pide Hibernate).
        receta.getPasos().clear();
        receta.getPasos().addAll(req.pasos());
        receta.getIngredientes().clear();
        receta.getIngredientes().addAll(req.ingredientes());
        return RecetaResponse.desdeEntidad(recetaRepository.save(receta));
    }

    // Borra una receta (solo ADMINISTRADOR); 404 si no existe.
    @Transactional
    public void eliminar(Long id, Long solicitanteId) {
        validarAdmin(solicitanteId);
        recetaRepository.delete(buscarReceta(id));
    }

    // Busca una receta por id o responde 404.
    private Receta buscarReceta(Long id) {
        return recetaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Receta no encontrada"));
    }

    // Responde 403 si el usuario del header no es ADMINISTRADOR (el rol lo entrega el microservicio usuarios).
    private void validarAdmin(Long solicitanteId) {
        if (!usuariosClient.obtenerRol(solicitanteId).equals("ADMINISTRADOR")) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para realizar esta acción");
        }
    }
}
