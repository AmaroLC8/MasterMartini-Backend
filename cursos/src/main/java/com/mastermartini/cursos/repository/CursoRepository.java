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

    // Reemplaza videoResumenUrl si falta o si aún tiene el video semilla antiguo equivocado.
    @Modifying
    @Transactional
    @Query("UPDATE Curso c SET c.videoResumenUrl = :url WHERE c.titulo = :titulo AND (c.videoResumenUrl IS NULL OR TRIM(c.videoResumenUrl) = '' OR c.videoResumenUrl = :urlAnterior)")
    int asignarVideoResumenSiFaltaOAntiguo(@Param("titulo") String titulo, @Param("url") String url, @Param("urlAnterior") String urlAnterior);

    // Completa videoUrl en lecciones semilla existentes que aún lo tengan vacío o null.
    @Modifying
    @Transactional
    @Query("UPDATE Leccion l SET l.videoUrl = :url WHERE l.titulo = :titulo AND (l.videoUrl IS NULL OR TRIM(l.videoUrl) = '')")
    int asignarVideoLeccionSiFalta(@Param("titulo") String titulo, @Param("url") String url);
}
