package com.giftcraft.giftcraft_api.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
    @Column(name = "contrasena_hash", nullable = false, length = 60)
    private String contrasenaHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Rol rol;
    protected Usuario() {
    }
    public Usuario(String nombre, String telefono, String correo, String contrasenaHash) {
        this(nombre, telefono, correo, contrasenaHash, Rol.CLIENTE);
    }
    public Usuario(String nombre, String telefono, String correo, String contrasenaHash, Rol rol) {
        actualizar(nombre, telefono, correo);
        this.contrasenaHash = contrasenaHash;
        this.rol = rol;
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
    public String getContrasenaHash() {
        return contrasenaHash;
    }
    public Rol getRol() {
        return rol;
    }
    public void setRol(Rol rol) {
        this.rol = rol;
    }
}