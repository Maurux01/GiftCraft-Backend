package com.giftcraft.giftcraft_api.controller;
import java.net.URI;
import java.util.concurrent.TimeUnit;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.giftcraft.giftcraft_api.config.OpenApiConfig;
import com.giftcraft.giftcraft_api.dto.ProductoRequest;
import com.giftcraft.giftcraft_api.dto.ProductoResponse;
import com.giftcraft.giftcraft_api.service.ProductoService;
import com.giftcraft.giftcraft_api.service.ImagenProducto;
@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private final ProductoService productos;
    public ProductoController(ProductoService productos) {
        this.productos = productos;
    }
    @GetMapping
    public List<ProductoResponse> listar() {
        return productos.listar();
    }
    @GetMapping("/{id}")
    public ProductoResponse consultar(@PathVariable Integer id) {
        return productos.consultar(id);
    }
    @GetMapping("/{id}/imagen")
    public ResponseEntity<byte[]> consultarImagen(@PathVariable Integer id,
                                                   @RequestParam(required = false) String color) {
        ImagenProducto imagen = productos.consultarImagen(id, color);
        return ResponseEntity.ok()
                .contentType(imagen.tipoContenido())
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePublic())
                .header("X-Content-Type-Options", "nosniff")
                .body(imagen.contenido());
    }
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest datos) {
        ProductoResponse respuesta = productos.crear(datos);
        URI ubicacion = URI.create("/api/productos/" + respuesta.id());
        return ResponseEntity.created(ubicacion).body(respuesta);
    }
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Integer id,
                                       @Valid @RequestBody ProductoRequest datos) {
        return productos.actualizar(id, datos);
    }
    @SecurityRequirement(name = OpenApiConfig.BEARER)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productos.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}