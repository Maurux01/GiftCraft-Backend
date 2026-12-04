package com.giftcraft.giftcraft_api.controller;
import java.net.URI;
import java.util.List;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.giftcraft.giftcraft_api.dto.EnvioRequest;
import com.giftcraft.giftcraft_api.dto.PedidoRequest;
import com.giftcraft.giftcraft_api.dto.PedidoResponse;
import com.giftcraft.giftcraft_api.service.PedidoService;
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoService pedidos;
    public PedidoController(PedidoService pedidos) {
        this.pedidos = pedidos;
    }
    @GetMapping
    public List<PedidoResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return pedidos.listar(usuarioId(jwt), esAdmin(jwt));
    }
    @GetMapping("/{id}")
    public PedidoResponse consultar(@PathVariable("id") Integer id,
                                    @AuthenticationPrincipal Jwt jwt) {
        return pedidos.consultar(id, usuarioId(jwt), esAdmin(jwt));
    }
    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@AuthenticationPrincipal Jwt jwt,
                                                 @Valid @RequestBody PedidoRequest datos) {
        PedidoResponse respuesta = pedidos.crear(usuarioId(jwt), datos);
        URI ubicacion = URI.create("/api/pedidos/" + respuesta.id());
        return ResponseEntity.created(ubicacion).body(respuesta);
    }
    @PutMapping("/{id}/envio")
    public PedidoResponse actualizar(@PathVariable("id") Integer id,
                                     @AuthenticationPrincipal Jwt jwt,
                                     @Valid @RequestBody EnvioRequest datos) {
        return pedidos.actualizarEnvio(id, usuarioId(jwt), datos);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable("id") Integer id,
                                         @AuthenticationPrincipal Jwt jwt) {
        pedidos.eliminar(id, usuarioId(jwt));
        return ResponseEntity.noContent().build();
    }
    private Integer usuarioId(Jwt jwt) {
        return Integer.valueOf(jwt.getSubject());
    }
    private boolean esAdmin(Jwt jwt) {
        return "ADMIN".equals(jwt.getClaimAsString("rol"));
    }
}