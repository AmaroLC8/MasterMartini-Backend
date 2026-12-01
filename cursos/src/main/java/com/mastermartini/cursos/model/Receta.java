package com.mastermartini.cursos.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Entidad de una receta o ficha técnica (en la app es el modelo "Curso"), guardada en la tabla "recetas".
// @Entity: la clase se guarda en la base de datos. @Table: nombre de la tabla.
@Entity
@Table(name = "recetas")
public class Receta {

    // @Id: llave primaria. @GeneratedValue(IDENTITY): MySQL genera el id autoincremental.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column(nullable = false): columna NOT NULL.
    @Column(nullable = false)
    private String titulo;

    // Producto Master Martini principal de la receta, ej. "Chocolate Ariba".
    @Column(nullable = false)
    private String insumo;

    @Column(nullable = false)
    private String chef;

    // Duración como texto, ej. "15 min".
    @Column(nullable = false)
    private String duracion;

    // Pasos en orden. @ElementCollection: lista de textos en una tabla aparte (receta_pasos).
    // @CollectionTable: tabla y columna que la une con la receta. @OrderColumn: guarda la posición de cada paso.
    @ElementCollection
    @CollectionTable(name = "receta_pasos", joinColumns = @JoinColumn(name = "receta_id"))
    @OrderColumn(name = "orden")
    @Column(name = "texto", nullable = false)
    private List<String> pasos = new ArrayList<>();

    // "Chocolatería", "Pastelería", "Panadería", "Heladería", "Decoración" o "Cocina".
    @Column(nullable = false)
    private String categoria;

    // columnDefinition = "TEXT": permite textos más largos que VARCHAR(255).
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    // Ingredientes en orden, en la tabla receta_ingredientes.
    @ElementCollection
    @CollectionTable(name = "receta_ingredientes", joinColumns = @JoinColumn(name = "receta_id"))
    @OrderColumn(name = "orden")
    @Column(name = "texto", nullable = false)
    private List<String> ingredientes = new ArrayList<>();

    // Ej. "Rinde 40 bombones".
    @Column(nullable = false)
    private String rendimiento;

    // "Fácil", "Media" o "Avanzada".
    @Column(nullable = false)
    private String dificultad;

    @Column(nullable = false)
    private boolean esVegano;

    // Video de la receta en Cloudinary (puede ser null).
    private String videoUrl;

    // Imagen de la receta en Cloudinary (puede ser null).
    private String imagenUrl;

    // Receta exclusiva del Plan Pro; Boolean nullable para que ddl-auto=update agregue la columna en bases existentes.
    private Boolean soloPlanPro;

    // Constructor vacío que necesita Hibernate.
    public Receta() {
    }

    // Constructor con todos los datos menos el id, usado al crear y en CatalogoSeeder.
    public Receta(String titulo, String insumo, String chef, String duracion, List<String> pasos,
                  String categoria, String descripcion, List<String> ingredientes, String rendimiento,
                  String dificultad, boolean esVegano, String videoUrl, String imagenUrl) {
        this.titulo = titulo;
        this.insumo = insumo;
        this.chef = chef;
        this.duracion = duracion;
        this.pasos = new ArrayList<>(pasos); // Copia modificable para Hibernate
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.ingredientes = new ArrayList<>(ingredientes);
        this.rendimiento = rendimiento;
        this.dificultad = dificultad;
        this.esVegano = esVegano;
        this.videoUrl = videoUrl;
        this.imagenUrl = imagenUrl;
    }

    // --- Getters y setters (las listas se modifican con clear() y addAll(), sin setter) ---
    public Long getId() { return id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getInsumo() { return insumo; }
    public void setInsumo(String insumo) { this.insumo = insumo; }

    public String getChef() { return chef; }
    public void setChef(String chef) { this.chef = chef; }

    public String getDuracion() { return duracion; }
    public void setDuracion(String duracion) { this.duracion = duracion; }

    public List<String> getPasos() { return pasos; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public List<String> getIngredientes() { return ingredientes; }

    public String getRendimiento() { return rendimiento; }
    public void setRendimiento(String rendimiento) { this.rendimiento = rendimiento; }

    public String getDificultad() { return dificultad; }
    public void setDificultad(String dificultad) { this.dificultad = dificultad; }

    public boolean isEsVegano() { return esVegano; }
    public void setEsVegano(boolean esVegano) { this.esVegano = esVegano; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    // null se trata como false (receta libre).
    public boolean isSoloPlanPro() { return Boolean.TRUE.equals(soloPlanPro); }
    public void setSoloPlanPro(Boolean soloPlanPro) { this.soloPlanPro = soloPlanPro; }
}
