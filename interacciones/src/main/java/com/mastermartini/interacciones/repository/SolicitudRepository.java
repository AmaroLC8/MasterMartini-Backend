package com.mastermartini.interacciones.repository;

import com.mastermartini.interacciones.model.EstadoSolicitud;
import com.mastermartini.interacciones.model.Solicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Acceso a la tabla "solicitudes"; Spring Data arma el SQL desde el nombre de cada método.
public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {

    // Solicitudes de un usuario, la más nueva primero.
    List<Solicitud> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    // Todas las solicitudes, la más nueva primero.
    List<Solicitud> findAllByOrderByFechaCreacionDesc();

    // Solicitudes de un estado, la más nueva primero.
    List<Solicitud> findByEstadoOrderByFechaCreacionDesc(EstadoSolicitud estado);

    // Borra todas las solicitudes de un usuario y devuelve cuántas borró.
    long deleteByUsuarioId(Long usuarioId);
}
