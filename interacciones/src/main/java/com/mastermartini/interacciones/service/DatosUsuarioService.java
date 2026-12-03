package com.mastermartini.interacciones.service;

import com.mastermartini.interacciones.repository.InscripcionRepository;
import com.mastermartini.interacciones.repository.PreguntaRepository;
import com.mastermartini.interacciones.repository.SolicitudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Borra los datos personales que interacciones guarda de un usuario cuando se elimina su cuenta.
// @Service: componente de lógica de negocio que Spring crea e inyecta en InternoController.
@Service
public class DatosUsuarioService {

    private static final Logger log = LoggerFactory.getLogger(DatosUsuarioService.class);

    private final InscripcionRepository inscripcionRepository;
    private final PreguntaRepository preguntaRepository;
    private final SolicitudRepository solicitudRepository;

    // Spring entrega los repositorios por el constructor.
    public DatosUsuarioService(InscripcionRepository inscripcionRepository,
                               PreguntaRepository preguntaRepository,
                               SolicitudRepository solicitudRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.preguntaRepository = preguntaRepository;
        this.solicitudRepository = solicitudRepository;
    }

    // Borra inscripciones (con su progreso), preguntas y solicitudes del usuario. Si no tiene nada, no hace nada.
    // @Transactional: todo o nada; si algo falla no se borra ninguno.
    @Transactional
    public void eliminarDatos(Long usuarioId) {
        long inscripciones = inscripcionRepository.deleteByUsuarioId(usuarioId);
        long preguntas = preguntaRepository.deleteByUsuarioId(usuarioId);
        long solicitudes = solicitudRepository.deleteByUsuarioId(usuarioId);
        log.info("Datos del usuario {} eliminados: {} inscripciones, {} preguntas, {} solicitudes",
                usuarioId, inscripciones, preguntas, solicitudes);
    }
}
