package com.mastermartini.cursos.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Entidad de un producto del catálogo comercial Master Martini, guardada en la tabla "productos".
// @Entity: la clase se guarda en la base de datos. @Table: nombre de la tabla.
@Entity
@Table(name = "productos")
public class Producto {

    // @Id: llave primaria. @GeneratedValue(IDENTITY): MySQL genera el id autoincremental.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column(nullable = false): columna NOT NULL.
    @Column(nullable = false)
    private String nombre;

    // Línea del producto, ej. "Margarinas" o "Cremas vegetales".
    @Column(nullable = false)
    private String linea;

    // columnDefinition = "TEXT": permite textos más largos que VARCHAR(255).
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    // Usos en orden. @ElementCollection: lista de textos en una tabla aparte (producto_usos).
    // @CollectionTable: tabla y columna que la une con el producto. @OrderColumn: guarda la posición de cada uso.
    @ElementCollection
    @CollectionTable(name = "producto_usos", joinColumns = @JoinColumn(name = "producto_id"))
    @OrderColumn(name = "orden")
    @Column(name = "texto", nullable = false)
    private List<String> usos = new ArrayList<>();

    @Column(nullable = false)
    private boolean esVegano;

    // Imagen del producto en Cloudinary (puede ser null).
    private String imagenUrl;

    // Constructor vacío que necesita Hibernate.
    public Producto() {
    }

    // Constructor con todos los datos menos el id, usado al crear y en CatalogoSeeder.
    public Producto(String nombre, String linea, String descripcion, List<String> usos,
                    boolean esVegano, String imagenUrl) {
        this.nombre = nombre;
        this.linea = linea;
        this.descripcion = descripcion;
        this.usos = new ArrayList<>(usos); // Copia modificable para Hibernate
        this.esVegano = esVegano;
        this.imagenUrl = imagenUrl;
    }

    // --- Getters y setters (la lista se modifica con clear() y addAll(), sin setter) ---
    public Long getId() { return id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getLinea() { return linea; }
    public void setLinea(String linea) { this.linea = linea; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public List<String> getUsos() { return usos; }

    public boolean isEsVegano() { return esVegano; }
    public void setEsVegano(boolean esVegano) { this.esVegano = esVegano; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
}
