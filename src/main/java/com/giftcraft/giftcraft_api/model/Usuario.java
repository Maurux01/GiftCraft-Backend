package com.giftcraft.giftcraft_api.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

//Entity para crear la entidad (tabla usuarios)
@Entity
@Table(name = "usuarios")
public class Usuario {
    //Id es la PK
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //columnas de la tabla con sus respectivos valores y condiciones
    @Column(name = "user_id")
    private Integer id;
    @Column(name = "nombre_usuario", nullable = false, length = 50)
    private String nombre;
    @Column(name = "telefono_usuario", nullable = false, length = 10)
    private String telefono;
    @Column(nullable = false, length = 100, unique = true)
    private String correo;

    //Constructores vacio y llenos
    protected Usuario() {
    }
    public Usuario(String nombre, String telefono, String correo) {
        actualizar(nombre, telefono, correo);
    }

    //Funcion para actuailizar datos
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
