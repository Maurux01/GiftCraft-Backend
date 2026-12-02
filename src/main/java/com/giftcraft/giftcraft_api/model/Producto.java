package com.giftcraft.giftcraft_api.model;
import jakarta.persistence.Entity;
import jakarta.persistence.*;


@Entity
@Table(name="Producto")

public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id_producto;
    private String nombre_producto;
    private String categoria;
    private String descripcion;
    private double  precio;
    private String  colores;
    private String  tamanos;
    private String  imagen;

    //constructor vacio
    public Producto() {
    }
    //constructor con todo
    public Producto(Long id_producto, String nombre_producto, String categoria, String descripcion, double precio, String tamanos, String colores, String imagen) {
        this.id_producto = id_producto;
        this.nombre_producto = nombre_producto;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.precio = precio;
        this.tamanos = tamanos;
        this.colores = colores;
        this.imagen = imagen;
    }

    //getters
    public String getImagen() {
        return imagen;
    }

    public String getTamanos() {
        return tamanos;
    }

    public Long getId_producto() {
        return id_producto;
    }

    public String getNombre_producto() {
        return nombre_producto;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public String getColores() {
        return colores;
    }

    // setters
    public void setId_producto(Long id_producto) {
        this.id_producto = id_producto;
    }

    public void setNombre_producto(String nombre_producto) {
        this.nombre_producto = nombre_producto;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setTamanos(String tamanos) {
        this.tamanos = tamanos;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public void setColores(String colores) {
        this.colores = colores;
    }

}