package com.mastermartini.cursos.repository;

import com.mastermartini.cursos.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Acceso a la tabla "recetas": JpaRepository ya trae save, findAll, findById, delete y count.
public interface RecetaRepository extends JpaRepository<Receta, Long> {

    // Marca como exclusivas (true) las recetas de la lista que aún no tienen valor; devuelve cuántas cambió.
    // @Query: consulta JPQL escrita a mano. @Modifying: es un UPDATE, no un SELECT.
    // @Transactional: los UPDATE necesitan una transacción.
    @Modifying
    @Transactional
    @Query("UPDATE Receta r SET r.soloPlanPro = true WHERE r.soloPlanPro IS NULL AND r.id IN :ids")
    // @Param: une el parámetro con :ids de la consulta.
    int marcarExclusivasSinValor(@Param("ids") List<Long> ids);

    // Deja en false las recetas que siguen sin valor (las que no son exclusivas).
    @Modifying
    @Transactional
    @Query("UPDATE Receta r SET r.soloPlanPro = false WHERE r.soloPlanPro IS NULL")
    int marcarLibresSinValor();

    // Actualiza el chef a Equipo técnico Master Martini solo en recetas con nombres iniciales antiguos.
    @Modifying
    @Transactional
    @Query("UPDATE Receta r SET r.chef = :nuevoChef WHERE r.chef IN :chefsAntiguos")
    int actualizarChefsIniciales(@Param("nuevoChef") String nuevoChef, @Param("chefsAntiguos") List<String> chefsAntiguos);
}
