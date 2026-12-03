package com.mastermartini.usuarios.service;

import com.mastermartini.usuarios.client.InteraccionesClient;
import com.mastermartini.usuarios.config.JwtService;
import com.mastermartini.usuarios.dto.*;
import com.mastermartini.usuarios.exception.ApiException;
import com.mastermartini.usuarios.model.PlanProMotivo;
import com.mastermartini.usuarios.model.Rol;
import com.mastermartini.usuarios.model.Usuario;
import com.mastermartini.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

// Contiene la lógica de negocio de los usuarios: registro, login, recuperación de contraseña,
// perfil y administración (Plan Pro, roles y eliminación). El controlador solo llama a estos métodos.
// @Service: marca la clase como componente de lógica de negocio; Spring crea una sola instancia
// y la inyecta donde se necesite (por ejemplo, en UsuarioController).
@Service
public class UsuarioService {

    // Logger para escribir mensajes en la consola (aquí se "envía" el código de recuperación).
    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

    // Mensajes que se repiten en varios métodos.
    private static final String SIN_PERMISO = "No tienes permiso para realizar esta acción";
    private static final String CODIGO_INVALIDO = "Código de recuperación inválido o vencido";

    // Duraciones permitidas del Plan Pro, en meses.
    private static final Set<Integer> MESES_PLAN_PRO = Set.of(1, 3, 12);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final InteraccionesClient interaccionesClient;

    // Spring entrega el repositorio, el codificador de contraseñas, el generador de tokens
    // y el cliente de interacciones por el constructor.
    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                          InteraccionesClient interaccionesClient) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.interaccionesClient = interaccionesClient;
    }

    // Registra un nuevo usuario con rol CLIENTE y sin Plan Pro; responde 409 si el correo o el RUT ya existen.
    @Transactional
    public SesionResponse registrar(RegistroRequest req) {
        String correo = normalizarCorreo(req.correo());
        String rut = normalizarRut(req.rut());

        if (!Boolean.TRUE.equals(req.aceptaPrivacidad())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debes aceptar la política de privacidad para crear tu cuenta");
        }
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ApiException(HttpStatus.CONFLICT, "El correo ya esta registrado");
        }
        if (usuarioRepository.existsByRut(rut)) {
            throw new ApiException(HttpStatus.CONFLICT, "El rut ya esta registrado");
        }
        Usuario nuevo = new Usuario(
                req.nombre(),
                req.nombreNegocio(),
                rut,
                correo,
                req.telefono(),
                req.rubro(),
                req.personasNegocio(),
                passwordEncoder.encode(req.password()), // Se guarda el hash BCrypt, nunca la clave real
                Rol.CLIENTE,
                false
        );
        nuevo.aceptarPrivacidad(); // Guarda la fecha y la versión "1.0"
        nuevo.setFechaRegistro(LocalDateTime.now(Usuario.ZONA_CHILE).truncatedTo(ChronoUnit.SECONDS));
        Usuario guardado = usuarioRepository.save(nuevo);
        return crearSesion(guardado);
    }

    // Autentica con correo o RUT y contraseña y devuelve los datos con el token JWT.
    @Transactional(readOnly = true)
    public SesionResponse login(LoginRequest req) {
        // Primero se busca como correo y, si no aparece, como RUT.
        Usuario usuario = usuarioRepository.findByCorreo(normalizarCorreo(req.usuario()))
                .or(() -> usuarioRepository.findByRut(normalizarRut(req.usuario())))
                .orElseThrow(() -> new ApiException(
                        HttpStatus.UNAUTHORIZED, "RUT/correo o contraseña incorrectos"
                ));

        // matches compara la contraseña escrita con el hash guardado en la base de datos.
        if (!passwordEncoder.matches(req.password(), usuario.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "RUT/correo o contraseña incorrectos");
        }

        return crearSesion(usuario);
    }

    // Genera el token del usuario y lo agrega a sus datos.
    private SesionResponse crearSesion(Usuario usuario) {
        String token = jwtService.generarToken(usuario.getId(), usuario.getRol());
        return SesionResponse.desdeEntidad(usuario, token);
    }

    // Genera y registra un código de recuperación de 6 dígitos si el correo existe; no requiere autenticación.
    // Si el correo no existe no hace nada, así la respuesta es igual y no se revela qué correos están registrados.
    public void recuperar(RecuperarRequest req) {
        String correo = normalizarCorreo(req.correo());
        usuarioRepository.findByCorreo(correo).ifPresent(usuario -> {
            String codigo = String.format("%06d", new SecureRandom().nextInt(1_000_000));
            usuario.setCodigoRecuperacion(codigo);
            usuario.setCodigoExpira(LocalDateTime.now().plusMinutes(10)); // El código dura 10 minutos
            usuarioRepository.save(usuario);
            // No hay envío real de correos: el código se muestra en la consola del servidor.
            log.info("Código de recuperación para {}: {}", correo, codigo);
        });
    }

    // Valida el código de recuperación y su vigencia para restablecer la contraseña del usuario; no requiere autenticación.
    // Correo inexistente, código incorrecto y código vencido responden el mismo 400, para no revelar qué correos existen.
    @Transactional
    public void restablecer(RestablecerRequest req) {
        Usuario usuario = usuarioRepository.findByCorreo(normalizarCorreo(req.correo()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, CODIGO_INVALIDO));

        if (usuario.getCodigoRecuperacion() == null || !usuario.getCodigoRecuperacion().equals(req.codigo())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, CODIGO_INVALIDO);
        }
        if (usuario.getCodigoExpira() == null || usuario.getCodigoExpira().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, CODIGO_INVALIDO);
        }

        usuario.setPassword(passwordEncoder.encode(req.nuevaPassword()));
        // Se borra el código para que no se pueda volver a usar.
        usuario.setCodigoRecuperacion(null);
        usuario.setCodigoExpira(null);
        usuarioRepository.save(usuario);
    }

    // Obtiene los datos de un usuario por su ID; solo permitido para el propio usuario, VENTAS o ADMINISTRADOR.
    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long id, Long solicitanteId) {
        Usuario usuario = buscarUsuarioPorId(id);
        if (!id.equals(solicitanteId)) {
            verificarRol(solicitanteId, Rol.VENTAS, Rol.ADMINISTRADOR);
        }
        return UsuarioResponse.desdeEntidad(usuario);
    }

    // Actualiza perfil de un usuario; solo permitido para el propio usuario o ADMINISTRADOR.
    @Transactional
    public UsuarioResponse actualizarPerfil(Long id, ActualizarPerfilRequest req, Long solicitanteId) {
        Usuario usuario = buscarUsuarioPorId(id);
        if (!id.equals(solicitanteId)) {
            verificarRol(solicitanteId, Rol.ADMINISTRADOR);
        }

        usuario.setNombre(req.nombre());
        usuario.setNombreNegocio(req.nombreNegocio());
        usuario.setTelefono(req.telefono());
        usuario.setRubro(req.rubro());
        usuario.setPersonasNegocio(req.personasNegocio());

        return UsuarioResponse.desdeEntidad(usuarioRepository.save(usuario));
    }

    // Guarda la encuesta de bienvenida; solo el mismo usuario puede modificarla.
    @Transactional
    public UsuarioResponse guardarEncuesta(Long id, EncuestaRequest req, Long solicitanteId) {
        if (solicitanteId == null || !id.equals(solicitanteId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, SIN_PERMISO);
        }
        Usuario usuario = buscarUsuarioPorId(id);
        List<String> interesesLimpios = req.intereses() == null ? List.of()
                : req.intereses().stream().filter(s -> s != null && !s.isBlank()).map(String::trim).toList();
        usuario.getEncuestaIntereses().clear();
        usuario.getEncuestaIntereses().addAll(interesesLimpios);
        usuario.setEncuestaNivel(normalizarTextoOpcional(req.nivel()));
        usuario.setEncuestaUbicacion(normalizarTextoOpcional(req.ubicacion()));
        return UsuarioResponse.desdeEntidad(usuarioRepository.save(usuario));
    }

    // Lista todos los usuarios o los filtra por rol; solo permitido para VENTAS o ADMINISTRADOR.
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Rol rolFiltro, Long solicitanteId) {
        verificarRol(solicitanteId, Rol.VENTAS, Rol.ADMINISTRADOR);
        List<Usuario> usuarios = (rolFiltro == null)
                ? usuarioRepository.findAll()
                : usuarioRepository.findByRol(rolFiltro);
        return usuarios.stream().map(UsuarioResponse::desdeEntidad).toList();
    }

    // Activa (por 1, 3 o 12 meses) o quita el Plan Pro de un usuario; solo permitido para VENTAS o ADMINISTRADOR.
    @Transactional
    public UsuarioResponse cambiarPlanPro(Long id, PlanProRequest req, Long solicitanteId) {
        Usuario vendedor = verificarRol(solicitanteId, Rol.VENTAS, Rol.ADMINISTRADOR);
        Usuario usuario = buscarUsuarioPorId(id);

        if (req.activo()) {
            if (req.meses() == null || !MESES_PLAN_PRO.contains(req.meses())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Los meses del Plan Pro deben ser 1, 3 o 12");
            }
            // Si el plan sigue vigente se extiende desde su vencimiento; si no, desde hoy.
            LocalDate desde = usuario.tienePlanProVigente() ? usuario.getPlanProHasta() : Usuario.hoyEnChile();
            usuario.setPlanProHasta(desde.plusMonths(req.meses()));
            usuario.setPlanProMotivo(req.motivo() == null ? PlanProMotivo.COMPRAS : req.motivo());
            usuario.setPlanProActivadoPor(vendedor.getNombre());
            usuario.setPlanProAntiguo(true); // Columna antigua al día
        } else {
            // Queda sin plan desde ya.
            usuario.setPlanProHasta(null);
            usuario.setPlanProMotivo(null);
            usuario.setPlanProActivadoPor(null);
            usuario.setPlanProAntiguo(false); // Así la migración no lo vuelve a activar
        }
        return UsuarioResponse.desdeEntidad(usuarioRepository.save(usuario));
    }

    // Indicadores de clientes y Plan Pro para el panel; solo VENTAS o ADMINISTRADOR.
    @Transactional(readOnly = true)
    public IndicadoresUsuariosResponse indicadores(Long solicitanteId) {
        verificarRol(solicitanteId, Rol.VENTAS, Rol.ADMINISTRADOR);
        List<Usuario> todos = usuarioRepository.findAll();
        List<Usuario> clientes = todos.stream().filter(u -> u.getRol() == Rol.CLIENTE).toList();
        List<Usuario> conPlan = todos.stream().filter(Usuario::tienePlanProVigente).toList();

        // Nuevos: con fecha de registro dentro de los últimos 30 días.
        LocalDateTime hace30Dias = LocalDateTime.now(Usuario.ZONA_CHILE).minusDays(30);
        long nuevos = clientes.stream()
                .filter(u -> u.getFechaRegistro() != null && u.getFechaRegistro().isAfter(hace30Dias))
                .count();

        // TreeMap: rubros en orden alfabético.
        Map<String, Long> porRubro = new TreeMap<>();
        clientes.forEach(u -> porRubro.merge(u.getRubro(), 1L, Long::sum));

        // Por vencer: el último día del plan cae dentro de los próximos 7 días.
        LocalDate limite = Usuario.hoyEnChile().plusDays(7);
        long porVencer = conPlan.stream().filter(u -> !u.getPlanProHasta().isAfter(limite)).count();

        // Parten en 0 para que siempre aparezcan COMPRAS y PAGO.
        Map<String, Long> porMotivo = new LinkedHashMap<>();
        for (PlanProMotivo motivo : PlanProMotivo.values()) {
            porMotivo.put(motivo.name(), 0L);
        }
        conPlan.stream().filter(u -> u.getPlanProMotivo() != null)
                .forEach(u -> porMotivo.merge(u.getPlanProMotivo().name(), 1L, Long::sum));

        return new IndicadoresUsuariosResponse(clientes.size(), nuevos, porRubro, conPlan.size(), porVencer, porMotivo);
    }

    // Cambia el rol de un usuario; solo permitido para ADMINISTRADOR y nunca sobre su propia cuenta.
    @Transactional
    public UsuarioResponse cambiarRol(Long id, CambiarRolRequest req, Long solicitanteId) {
        verificarRol(solicitanteId, Rol.ADMINISTRADOR);
        if (id.equals(solicitanteId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes cambiar tu propio rol");
        }
        Usuario usuario = buscarUsuarioPorId(id);
        usuario.setRol(req.rol());
        return UsuarioResponse.desdeEntidad(usuarioRepository.save(usuario));
    }

    // Elimina un usuario; solo permitido para ADMINISTRADOR y nunca sobre su propia cuenta.
    @Transactional
    public void eliminar(Long id, Long solicitanteId) {
        verificarRol(solicitanteId, Rol.ADMINISTRADOR);
        if (id.equals(solicitanteId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta");
        }
        Usuario usuario = buscarUsuarioPorId(id); // Responde 404 si no existe
        borrarConSusDatos(usuario, "No pudimos eliminar la cuenta ahora, inténtalo más tarde");
    }

    // Elimina la cuenta de quien hace la petición (DELETE /api/usuarios/yo); un ADMINISTRADOR no puede.
    @Transactional
    public void eliminarMiCuenta(Long solicitanteId) {
        Usuario usuario = buscarUsuarioPorId(solicitanteId);
        if (usuario.getRol() == Rol.ADMINISTRADOR) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Un administrador no puede eliminar su propia cuenta");
        }
        borrarConSusDatos(usuario, "No pudimos eliminar tu cuenta ahora, inténtalo más tarde");
    }

    // Primero pide a interacciones borrar sus datos; si no responde, 503 y el usuario NO se borra (sin datos huérfanos).
    private void borrarConSusDatos(Usuario usuario, String mensajeError) {
        if (!interaccionesClient.eliminarDatosUsuario(usuario.getId())) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, mensajeError);
        }
        usuarioRepository.delete(usuario);
    }

    // Convierte cadenas vacías o nulas en null para columnas opcionales.
    private String normalizarTextoOpcional(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    // Busca un usuario por ID o responde 404 si no existe.
    private Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    // Verifica que quien hace la petición (header X-Usuario-Id) exista y tenga uno de los roles permitidos;
    // si no, responde 403. Devuelve al solicitante.
    private Usuario verificarRol(Long solicitanteId, Rol... rolesPermitidos) {
        if (solicitanteId == null) {
            throw new ApiException(HttpStatus.FORBIDDEN, SIN_PERMISO);
        }
        Usuario solicitante = usuarioRepository.findById(solicitanteId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, SIN_PERMISO));
        boolean autorizado = Arrays.asList(rolesPermitidos).contains(solicitante.getRol());
        if (!autorizado) {
            throw new ApiException(HttpStatus.FORBIDDEN, SIN_PERMISO);
        }
        return solicitante;
    }

    // Deja el correo sin espacios y en minúsculas, para que "Ana@Mail.com " y "ana@mail.com" sean el mismo.
    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase();
    }

    // Deja el RUT sin puntos, sin espacios y en mayúsculas (la "k" queda como "K"): "12.345.678-k" -> "12345678-K".
    private String normalizarRut(String rut) {
        return rut.replace(".", "").trim().toUpperCase();
    }
}
