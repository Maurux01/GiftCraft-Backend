package com.giftcraft.giftcraft_api.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer id;
    @Column(name = "nombre_usuario", nullable = false, length = 50)
    private String nombre;
    @Column(name = "telefono_usuario", nullable = false, length = 10)
    private String telefono;
    @Column(nullable = false, length = 100, unique = true)
    private String correo;
    protected Usuario() {
    }
    public Usuario(String nombre, String telefono, String correo) {
        actualizar(nombre, telefono, correo);
    }
    public void actualizar(String nombre, String telefono, String correo) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }
    public Integer getId() {
        return id;
    }
    public String getNombre() {
        return nombre;
    }
    public String getTelefono() {
        return telefono;
    }
    public String getCorreo() {
        return correo;
    }
}