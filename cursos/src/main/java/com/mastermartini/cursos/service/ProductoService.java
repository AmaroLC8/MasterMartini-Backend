package com.mastermartini.cursos.service;

import com.mastermartini.cursos.client.UsuariosClient;
import com.mastermartini.cursos.dto.ProductoRequest;
import com.mastermartini.cursos.dto.ProductoResponse;
import com.mastermartini.cursos.exception.ApiException;
import com.mastermartini.cursos.model.Producto;
import com.mastermartini.cursos.repository.ProductoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de los productos: ver es público; crear, editar y borrar es solo para ADMINISTRADOR.
// @Service: componente de lógica de negocio que Spring crea e inyecta en ProductoController.
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final UsuariosClient usuariosClient;

    // Spring entrega el repositorio y el cliente de usuarios por el constructor.
    public ProductoService(ProductoRepository productoRepository, UsuariosClient usuariosClient) {
        this.productoRepository = productoRepository;
        this.usuariosClient = usuariosClient;
    }

    // Lista todos los productos ordenados por id.
    // @Transactional(readOnly = true): transacción de solo lectura, para poder leer la lista LAZY al armar el DTO.
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll(Sort.by("id")).stream().map(ProductoResponse::desdeEntidad).toList();
    }

    // Devuelve un producto o 404 si no existe.
    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Long id) {
        return ProductoResponse.desdeEntidad(buscarProducto(id));
    }

    // Crea un producto (solo ADMINISTRADOR).
    // @Transactional: si algo falla no se guarda nada.
    @Transactional
    public ProductoResponse crear(ProductoRequest req, Long solicitanteId) {
        validarAdmin(solicitanteId);
        Producto nuevo = new Producto(req.nombre(), req.linea(), req.descripcion(), req.usos(),
                req.esVegano(), req.imagenUrl());
        return ProductoResponse.desdeEntidad(productoRepository.save(nuevo));
    }

    // Reemplaza todos los datos de un producto (solo ADMINISTRADOR).
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req, Long solicitanteId) {
        validarAdmin(solicitanteId);
        Producto producto = buscarProducto(id);
        producto.setNombre(req.nombre());
        producto.setLinea(req.linea());
        producto.setDescripcion(req.descripcion());
        producto.setEsVegano(req.esVegano());
        producto.setImagenUrl(req.imagenUrl());
        // La lista se vacía y se vuelve a llenar (la misma lista, como pide Hibernate).
        producto.getUsos().clear();
        producto.getUsos().addAll(req.usos());
        return ProductoResponse.desdeEntidad(productoRepository.save(producto));
    }

    // Borra un producto (solo ADMINISTRADOR); 404 si no existe.
    @Transactional
    public void eliminar(Long id, Long solicitanteId) {
        validarAdmin(solicitanteId);
        productoRepository.delete(buscarProducto(id));
    }

    // Busca un producto por id o responde 404.
    private Producto buscarProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    // Responde 403 si el usuario del header no es ADMINISTRADOR (el rol lo entrega el microservicio usuarios).
    private void validarAdmin(Long solicitanteId) {
        if (!usuariosClient.obtenerRol(solicitanteId).equals("ADMINISTRADOR")) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para realizar esta acción");
        }
    }
}
