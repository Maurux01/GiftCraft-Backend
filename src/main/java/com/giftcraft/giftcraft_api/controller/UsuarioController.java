package com.giftcraft.giftcraft_api.controller;
import java.net.URI;
import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.giftcraft.giftcraft_api.config.OpenApiConfig;
import com.giftcraft.giftcraft_api.dto.LoginRequest;
import com.giftcraft.giftcraft_api.dto.RegistroRequest;
import com.giftcraft.giftcraft_api.dto.TokenResponse;
import com.giftcraft.giftcraft_api.dto.UsuarioRequest;
import com.giftcraft.giftcraft_api.dto.UsuarioResponse;
import com.giftcraft.giftcraft_api.service.UsuarioService;
@RestController
public class UsuarioController {
    private final UsuarioService usuarios;
    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @GetMapping("/api/usuarios")
    public List<UsuarioResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return usuarios.listar(usuarioId(jwt), esAdmin(jwt));
    }
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @GetMapping("/api/usuarios/{id}")
    public UsuarioResponse consultar(@PathVariable Integer id, @AuthenticationPrincipal Jwt jwt) {
        return usuarios.consultar(id, usuarioId(jwt), esAdmin(jwt));
    }
    @PostMapping({"/api/usuarios", "/registro"})
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody RegistroRequest datos) {
        UsuarioResponse respuesta = usuarios.registrar(datos);
        URI ubicacion = URI.create("/api/usuarios/" + respuesta.id());
        return ResponseEntity.created(ubicacion).body(respuesta);
    }
    @PostMapping({"/api/usuarios/login", "/login"})
    public TokenResponse login(@Valid @RequestBody LoginRequest datos) {
        return usuarios.login(datos);
    }
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @PutMapping("/api/usuarios/{id}")
    public UsuarioResponse actualizar(@PathVariable Integer id, @AuthenticationPrincipal Jwt jwt,
@Valid @RequestBody UsuarioRequest datos) {
        return usuarios.actualizar(id, usuarioId(jwt), esAdmin(jwt), datos);
    }
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @DeleteMapping("/api/usuarios/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id, @AuthenticationPrincipal Jwt jwt) {
        usuarios.eliminar(id, usuarioId(jwt), esAdmin(jwt));
        return ResponseEntity.noContent().build();
    }
    private Integer usuarioId(Jwt jwt) {
        return Integer.valueOf(jwt.getSubject());
    }
    private boolean esAdmin(Jwt jwt) {
        return "ADMIN".equals(jwt.getClaimAsString("rol"));
    }
}