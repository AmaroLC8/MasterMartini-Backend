package com.mastermartini.cursos.repository;

import com.mastermartini.cursos.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

// Acceso a la tabla "productos": JpaRepository ya trae save, findAll, findById, delete y count.
public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
