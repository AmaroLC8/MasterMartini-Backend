package com.mastermartini.interacciones.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Solicitud de cotización de un cliente (tabla "solicitudes").
// @Entity: se guarda en la base de datos. @Table: nombre de la tabla.
@Entity
@Table(name = "solicitudes")
public class Solicitud {

    // @Id: llave primaria. @GeneratedValue(IDENTITY): MySQL la genera (autoincremental).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Id del cliente que pide la cotización. @Column(nullable = false): NOT NULL.
    @Column(nullable = false)
    private Long usuarioId;

    // Datos de contacto del cliente, copiados desde usuarios al crear.
    @Column(nullable = false)
    private String clienteNombre;

    @Column(nullable = false)
    private String clienteCorreo;

    private String clienteTelefono;

    // Id del producto del catálogo (opcional).
    private Integer productoId;

    @Column(nullable = false)
    private String productoNombre;

    // Cantidad en texto libre, ej. "5 kg".
    @Column(nullable = false)
    private String cantidad;

    @Column(nullable = false)
    private String comuna;

    // Comentario opcional; length = 500 deja la columna en VARCHAR(500).
    @Column(length = 500)
    private String comentario;

    // @Enumerated(STRING): guarda el nombre del estado ("NUEVA") y no su posición.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoSolicitud estado;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;

    // Nombre del vendedor que la atendió; null mientras nadie la atienda.
    private String atendidaPor;

    // Constructor vacío que necesita Hibernate.
    public Solicitud() {
    }

    // Constructor usado al crear y en DataSeeder: parte NUEVA y con ambas fechas iguales.
    public Solicitud(Long usuarioId, String clienteNombre, String clienteCorreo, String clienteTelefono,
                     Integer productoId, String productoNombre, String cantidad, String comuna,
                     String comentario, LocalDateTime fechaCreacion) {
        this.usuarioId = usuarioId;
        this.clienteNombre = clienteNombre;
        this.clienteCorreo = clienteCorreo;
        this.clienteTelefono = clienteTelefono;
        this.productoId = productoId;
        this.productoNombre = productoNombre;
        this.cantidad = cantidad;
        this.comuna = comuna;
        this.comentario = comentario;
        this.estado = EstadoSolicitud.NUEVA;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaCreacion;
    }

    // --- Getters y Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public String getClienteCorreo() { return clienteCorreo; }
    public void setClienteCorreo(String clienteCorreo) { this.clienteCorreo = clienteCorreo; }

    public String getClienteTelefono() { return clienteTelefono; }
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }

    public Integer getProductoId() { return productoId; }
    public void setProductoId(Integer productoId) { this.productoId = productoId; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public String getCantidad() { return cantidad; }
    public void setCantidad(String cantidad) { this.cantidad = cantidad; }

    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public EstadoSolicitud getEstado() { return estado; }
    public void setEstado(EstadoSolicitud estado) { this.estado = estado; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public String getAtendidaPor() { return atendidaPor; }
    public void setAtendidaPor(String atendidaPor) { this.atendidaPor = atendidaPor; }
}
