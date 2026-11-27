package com.mastermartini.cursos.repository;

import com.mastermartini.cursos.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;

// Acceso a la tabla "recetas": JpaRepository ya trae save, findAll, findById, delete y count.
public interface RecetaRepository extends JpaRepository<Receta, Long> {
}
