package com.mastermartini.cursos.repository;

import com.mastermartini.cursos.model.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Acceso a la tabla "capacitaciones". Al extender JpaRepository ya trae save, findAll, findById,
// delete, count, etc., sin escribir SQL. Los filtros de categoría y gratis se aplican en CursoService.
public interface CursoRepository extends JpaRepository<Curso, Long> {

    // Reemplaza videoResumenUrl si falta o si aún tiene una URL semilla antigua o muy pesada.
    @Modifying
    @Transactional
    @Query("UPDATE Curso c SET c.videoResumenUrl = :url WHERE c.titulo = :titulo AND (c.videoResumenUrl IS NULL OR TRIM(c.videoResumenUrl) = '' OR c.videoResumenUrl IN :urlsAnteriores)")
    int asignarVideoResumenSiFaltaOAntiguo(@Param("titulo") String titulo, @Param("url") String url, @Param("urlsAnteriores") List<String> urlsAnteriores);

    // Completa o reemplaza videoUrl en lecciones semilla si falta o tiene una URL 4K pesada.
    @Modifying
    @Transactional
    @Query("UPDATE Leccion l SET l.videoUrl = :url WHERE l.titulo = :titulo AND (l.videoUrl IS NULL OR TRIM(l.videoUrl) = '' OR l.videoUrl IN :urlsAnteriores)")
    int asignarVideoLeccionSiFaltaOAntiguo(@Param("titulo") String titulo, @Param("url") String url, @Param("urlsAnteriores") List<String> urlsAnteriores);
}
