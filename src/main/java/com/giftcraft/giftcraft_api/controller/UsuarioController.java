package com.giftcraft.giftcraft_api.controller;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.giftcraft.giftcraft_api.dto.LoginRequest;
import com.giftcraft.giftcraft_api.dto.UsuarioRequest;
import com.giftcraft.giftcraft_api.dto.UsuarioResponse;
import com.giftcraft.giftcraft_api.service.UsuarioService;

@RestController
public class UsuarioController {
    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/api/usuarios")
    public List<UsuarioResponse> listar() {
        return usuarios.listar();
    }

    @GetMapping("/api/usuarios/{id}")
    public UsuarioResponse consultar(@PathVariable Integer id) {
        return usuarios.consultar(id);
    }

    @PostMapping({"/api/usuarios", "/registro"})
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest datos) {
        UsuarioResponse respuesta = usuarios.crear(datos);
        URI ubicacion = URI.create("/api/usuarios/" + respuesta.id());
        return ResponseEntity.created(ubicacion).body(respuesta);
    }

    @PostMapping({"/api/usuarios/login", "/login"})
    public UsuarioResponse login(@Valid @RequestBody LoginRequest datos) {
        return usuarios.login(datos.correo());
    }

    @PutMapping("/api/usuarios/{id}")
    public UsuarioResponse actualizar(@PathVariable Integer id,
                                      @Valid @RequestBody UsuarioRequest datos) {
        return usuarios.actualizar(id, datos);
    }

    @DeleteMapping("/api/usuarios/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        usuarios.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
