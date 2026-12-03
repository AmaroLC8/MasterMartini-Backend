package com.mastermartini.usuarios.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// Entidad que representa la tabla "usuarios" en MySQL: cada objeto Usuario es una fila.
// Hibernate crea o actualiza la tabla automáticamente (spring.jpa.hibernate.ddl-auto=update).
// @Entity: marca la clase como entidad JPA, es decir, que se guarda en la base de datos.
// @Table: indica el nombre de la tabla.
@Entity
@Table(name = "usuarios")
public class Usuario {

    // @Id: llave primaria de la tabla. @GeneratedValue: MySQL genera el valor automáticamente.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Autoincremental: 1, 2, 3, 4...
    private Long id;

    // @Column: configura la columna (nullable = false equivale a NOT NULL, unique impide repetidos).
    @Column(nullable = false)
    private String nombre;

    @Column(length = 80) // Nullable para conservar usuarios existentes en BD
    private String nombreNegocio;

    @Column(nullable = false, unique = true, length = 12) // Impide RUTs repetidos en BD; se guarda sin puntos y con K mayúscula
    private String rut;

    @Column(nullable = false, unique = true) // Impide correos repetidos en BD; se guarda en minúsculas
    private String correo;

    @Column(nullable = false, length = 9)
    private String telefono;

    @Column(nullable = false)
    private String rubro;

    @Column(nullable = false)
    private String personasNegocio;

    @Column(nullable = false)
    private String password; // Guardará el hash BCrypt, nunca la clave real

    @Enumerated(EnumType.STRING) // Guarda "CLIENTE" como texto en MySQL, no como número 0
    @Column(nullable = false)
    private Rol rol = Rol.CLIENTE;

    @Column(name = "plan_pro", nullable = false) // Columna antigua true/false: solo sirve para migrar a planProHasta
    private boolean planProAntiguo = false;

    private LocalDate planProHasta; // Último día con Plan Pro (null = sin plan)
    private String planProActivadoPor; // Nombre del vendedor que lo activó (nullable)

    @Enumerated(EnumType.STRING) // Guarda "COMPRAS" o "PAGO" como texto
    private PlanProMotivo planProMotivo; // Motivo de la activación (nullable)

    // Intereses de la encuesta guardados en tabla aparte.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_encuesta_intereses", joinColumns = @JoinColumn(name = "usuario_id"))
    @OrderColumn(name = "orden")
    @Column(name = "interes", nullable = false)
    private List<String> encuestaIntereses = new ArrayList<>();

    private String encuestaNivel; // Nivel declarado en la encuesta (nullable)
    private String encuestaUbicacion; // Ubicación declarada en la encuesta (nullable)

    private LocalDateTime privacidadAceptadaEn; // Cuándo aceptó la política de privacidad (nullable en usuarios antiguos)
    private String versionPrivacidad; // Versión de la política que aceptó, ej: "1.0" (nullable)

    private LocalDateTime fechaRegistro; // Cuándo se registró (hora de Chile); null en usuarios antiguos

    // Se llenan solo cuando el usuario pide recuperar su contraseña
    private String codigoRecuperacion;
    private LocalDateTime codigoExpira;

    // Constructor vacío obligatorio para que Hibernate pueda leer filas desde MySQL
    public Usuario() {
    }

    // Constructor con todos los datos, usado al registrar y en DataSeeder (el id lo genera MySQL).
    public Usuario(String nombre, String nombreNegocio, String rut, String correo, String telefono,
                   String rubro, String personasNegocio, String password,
                   Rol rol, boolean planPro) {
        this.nombre = nombre;
        this.nombreNegocio = nombreNegocio;
        this.rut = rut;
        this.correo = correo;
        this.telefono = telefono;
        this.rubro = rubro;
        this.personasNegocio = personasNegocio;
        this.password = password;
        this.rol = rol;
        this.planProAntiguo = planPro; // Al arrancar, DataSeeder lo migra a planProHasta
    }

    // Versión vigente de la política de privacidad.
    public static final String VERSION_PRIVACIDAD_ACTUAL = "1.0";

    // Registra que acepta la política vigente ahora (hora de Chile, sin milisegundos).
    public void aceptarPrivacidad() {
        this.privacidadAceptadaEn = LocalDateTime.now(ZONA_CHILE).truncatedTo(ChronoUnit.SECONDS);
        this.versionPrivacidad = VERSION_PRIVACIDAD_ACTUAL;
    }

    // Zona horaria de Chile, para que "hoy" sea el mismo día que ve el usuario.
    public static final ZoneId ZONA_CHILE = ZoneId.of("America/Santiago");

    // Fecha de hoy en Chile.
    public static LocalDate hoyEnChile() {
        return LocalDate.now(ZONA_CHILE);
    }

    // true si tiene fecha de Plan Pro y aún no pasa (el último día cuenta como vigente).
    public boolean tienePlanProVigente() {
        return planProHasta != null && !planProHasta.isBefore(hoyEnChile());
    }

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getNombreNegocio() { return nombreNegocio; }
    public void setNombreNegocio(String nombreNegocio) { this.nombreNegocio = nombreNegocio; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getRubro() { return rubro; }
    public void setRubro(String rubro) { this.rubro = rubro; }

    public String getPersonasNegocio() { return personasNegocio; }
    public void setPersonasNegocio(String personasNegocio) { this.personasNegocio = personasNegocio; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public boolean isPlanProAntiguo() { return planProAntiguo; }
    public void setPlanProAntiguo(boolean planProAntiguo) { this.planProAntiguo = planProAntiguo; }

    public LocalDate getPlanProHasta() { return planProHasta; }
    public void setPlanProHasta(LocalDate planProHasta) { this.planProHasta = planProHasta; }

    public String getPlanProActivadoPor() { return planProActivadoPor; }
    public void setPlanProActivadoPor(String planProActivadoPor) { this.planProActivadoPor = planProActivadoPor; }

    public PlanProMotivo getPlanProMotivo() { return planProMotivo; }
    public void setPlanProMotivo(PlanProMotivo planProMotivo) { this.planProMotivo = planProMotivo; }

    public List<String> getEncuestaIntereses() { return encuestaIntereses; }

    public String getEncuestaNivel() { return encuestaNivel; }
    public void setEncuestaNivel(String encuestaNivel) { this.encuestaNivel = encuestaNivel; }

    public String getEncuestaUbicacion() { return encuestaUbicacion; }
    public void setEncuestaUbicacion(String encuestaUbicacion) { this.encuestaUbicacion = encuestaUbicacion; }

    public String getCodigoRecuperacion() { return codigoRecuperacion; }
    public void setCodigoRecuperacion(String codigoRecuperacion) { this.codigoRecuperacion = codigoRecuperacion; }

    public LocalDateTime getPrivacidadAceptadaEn() { return privacidadAceptadaEn; }
    public void setPrivacidadAceptadaEn(LocalDateTime privacidadAceptadaEn) { this.privacidadAceptadaEn = privacidadAceptadaEn; }

    public String getVersionPrivacidad() { return versionPrivacidad; }
    public void setVersionPrivacidad(String versionPrivacidad) { this.versionPrivacidad = versionPrivacidad; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public LocalDateTime getCodigoExpira() { return codigoExpira; }
    public void setCodigoExpira(LocalDateTime codigoExpira) { this.codigoExpira = codigoExpira; }
}
