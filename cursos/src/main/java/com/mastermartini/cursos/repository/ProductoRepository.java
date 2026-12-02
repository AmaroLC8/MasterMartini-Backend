package com.mastermartini.cursos.repository;

import com.mastermartini.cursos.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Acceso a la tabla "productos": JpaRepository ya trae save, findAll, findById, delete y count.
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Actualiza imagenUrl solo si el producto aún tiene una de las imágenes iniciales antiguas.
    @Modifying
    @Transactional
    @Query("UPDATE Producto p SET p.imagenUrl = :url WHERE p.nombre = :nombre AND (p.imagenUrl IS NULL OR TRIM(p.imagenUrl) = '' OR p.imagenUrl IN :urlsAntiguas)")
    int actualizarImagenSiAntigua(@Param("nombre") String nombre, @Param("url") String url, @Param("urlsAntiguas") List<String> urlsAntiguas);
}
