package com.giftcraft.giftcraft_api.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "producto_id")
    private Integer id;
    @Column(name = "nombre_producto", nullable = false, length = 50)
    private String nombre;
    @Column(nullable = false, length = 10)
    private String categoria;
    @Column(nullable = false, length = 100)
    private String descripcion;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;
    @Column(nullable = false, columnDefinition = "text")
    private String colores;
    @Column(nullable = false, length = 20)
    private String tamanos;
    @Column(nullable = false, columnDefinition = "text")
    private String imagen;
    @Column(name = "imagenes_por_color", columnDefinition = "text")
    private String imagenesPorColor;

    protected Producto() {
    }

    public Producto(String nombre, String categoria, String descripcion, BigDecimal precio,
                    String colores, String tamanos, String imagen, String imagenesPorColor) {
        actualizar(nombre, categoria, descripcion, precio, colores, tamanos, imagen, imagenesPorColor);
    }

    public void actualizar(String nombre, String categoria, String descripcion, BigDecimal precio,
                           String colores, String tamanos, String imagen, String imagenesPorColor) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.precio = precio;
        this.colores = colores;
        this.tamanos = tamanos;
        this.imagen = imagen;
        this.imagenesPorColor = imagenesPorColor;
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public String getColores() {
        return colores;
    }

    public String getTamanos() {
        return tamanos;
    }

    public String getImagen() {
        return imagen;
    }

    public String getImagenesPorColor() {
        return imagenesPorColor;
    }
}