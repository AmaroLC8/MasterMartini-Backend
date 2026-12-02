package com.mastermartini.interacciones.service;

import com.mastermartini.interacciones.client.UsuariosClient;
import com.mastermartini.interacciones.client.UsuariosClient.UsuarioRemoto;
import com.mastermartini.interacciones.dto.CambiarEstadoRequest;
import com.mastermartini.interacciones.dto.SolicitudRequest;
import com.mastermartini.interacciones.dto.SolicitudResponse;
import com.mastermartini.interacciones.exception.ApiException;
import com.mastermartini.interacciones.model.EstadoSolicitud;
import com.mastermartini.interacciones.model.Solicitud;
import com.mastermartini.interacciones.repository.SolicitudRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

// Lógica de las solicitudes de cotización: crear, ver las propias, listar (ventas) y cambiar estado.
// @Service: Spring crea una instancia y la inyecta en el controlador.
@Service
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final UsuariosClient usuariosClient;

    // Spring entrega el repositorio y el cliente por el constructor.
    public SolicitudService(SolicitudRepository solicitudRepository, UsuariosClient usuariosClient) {
        this.solicitudRepository = solicitudRepository;
        this.usuariosClient = usuariosClient;
    }

    // Crea una solicitud NUEVA; nombre, correo y teléfono se toman de usuarios.
    // @Transactional: todo el método en una sola transacción.
    @Transactional
    public SolicitudResponse crear(SolicitudRequest req, Long solicitanteId) {
        UsuarioRemoto cliente = usuariosClient.obtenerUsuario(solicitanteId);
        Solicitud nueva = new Solicitud(
                solicitanteId,
                cliente.nombre(),
                cliente.correo(),
                cliente.telefono(),
                req.productoId(),
                req.productoNombre().trim(),
                req.cantidad().trim(),
                req.comuna().trim(),
                textoOpcional(req.comentario()),
                ahora());
        return SolicitudResponse.desdeEntidad(solicitudRepository.save(nueva));
    }

    // Solicitudes del usuario, la más nueva primero.
    // @Transactional(readOnly = true): transacción de solo lectura.
    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarMias(Long solicitanteId) {
        return solicitudRepository.findByUsuarioIdOrderByFechaCreacionDesc(solicitanteId).stream()
                .map(SolicitudResponse::desdeEntidad)
                .toList();
    }

    // Lista para VENTAS/ADMINISTRADOR (filtro de estado opcional): NUEVA primero y luego la más nueva primero.
    @Transactional(readOnly = true)
    public List<SolicitudResponse> listar(EstadoSolicitud estado, Long solicitanteId) {
        validarVentas(solicitanteId);
        List<Solicitud> lista = estado == null
                ? solicitudRepository.findAllByOrderByFechaCreacionDesc()
                : solicitudRepository.findByEstadoOrderByFechaCreacionDesc(estado);
        // sorted es estable: sube las NUEVA sin perder el orden por fecha.
        return lista.stream()
                .sorted(Comparator.comparing((Solicitud s) -> s.getEstado() != EstadoSolicitud.NUEVA))
                .map(SolicitudResponse::desdeEntidad)
                .toList();
    }

    // Cambia el estado (VENTAS/ADMINISTRADOR) y guarda quién la atendió y cuándo.
    @Transactional
    public SolicitudResponse cambiarEstado(Long id, CambiarEstadoRequest req, Long solicitanteId) {
        UsuarioRemoto vendedor = validarVentas(solicitanteId);
        Solicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));
        solicitud.setEstado(EstadoSolicitud.valueOf(req.estado()));
        solicitud.setAtendidaPor(vendedor.nombre());
        solicitud.setFechaActualizacion(ahora());
        return SolicitudResponse.desdeEntidad(solicitudRepository.save(solicitud));
    }

    // Devuelve el usuario si es VENTAS o ADMINISTRADOR; si no, 403.
    private UsuarioRemoto validarVentas(Long solicitanteId) {
        UsuarioRemoto usuario = usuariosClient.obtenerUsuario(solicitanteId);
        if (!usuario.esAdministrador() && !"VENTAS".equals(usuario.rol())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para realizar esta acción");
        }
        return usuario;
    }

    // Recorta el texto; si queda vacío lo guarda como null.
    private String textoOpcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    // Fecha y hora actual sin milisegundos.
    private LocalDateTime ahora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
