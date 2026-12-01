package com.mastermartini.cursos.repository;

import com.mastermartini.cursos.model.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

// Acceso a la tabla "capacitaciones". Al extender JpaRepository ya trae save, findAll, findById,
// delete, count, etc., sin escribir SQL. Los filtros de categoría y gratis se aplican en CursoService.
public interface CursoRepository extends JpaRepository<Curso, Long> {

    // Completa videoResumenUrl en cursos semilla existentes que aún lo tengan vacío o null.
    // Respeta cualquier URL ya editada por un instructor o administrador.
    @Modifying
    @Transactional
    @Query("UPDATE Curso c SET c.videoResumenUrl = :url WHERE c.titulo = :titulo AND (c.videoResumenUrl IS NULL OR TRIM(c.videoResumenUrl) = '')")
    int asignarVideoResumenSiFalta(@Param("titulo") String titulo, @Param("url") String url);
}
