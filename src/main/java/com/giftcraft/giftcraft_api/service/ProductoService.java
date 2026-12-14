package com.giftcraft.giftcraft_api.service;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import com.giftcraft.giftcraft_api.dto.ProductoRequest;
import com.giftcraft.giftcraft_api.dto.ProductoResponse;
import com.giftcraft.giftcraft_api.excepction.ConflictoException;
import com.giftcraft.giftcraft_api.excepction.RecursoNoEncontradoException;
import com.giftcraft.giftcraft_api.model.Producto;
import com.giftcraft.giftcraft_api.repository.DetallePedidoRepository;
import com.giftcraft.giftcraft_api.repository.ProductoCatalogoProjection;
import com.giftcraft.giftcraft_api.repository.ProductoRepository;
@Service
public class ProductoService {
    private final ProductoRepository productos;
    private final DetallePedidoRepository detalles;
    private final JsonMapper objectMapper;
    public ProductoService(ProductoRepository productos, DetallePedidoRepository detalles,
                           JsonMapper objectMapper) {
        this.productos = productos;
        this.detalles = detalles;
        this.objectMapper = objectMapper;
    }
    public List<ProductoResponse> listar() {
        return productos.listarCatalogo().stream().map(this::aRespuesta).toList();
    }
    public ProductoResponse consultar(Integer id) {
        return productos.buscarCatalogoPorId(id).map(this::aRespuesta).orElseThrow(
                () -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
    }
    public ImagenProducto consultarImagen(Integer id, String color) {
        String imagen = null;
        if (color != null && !color.isBlank()) {
            String json = productos.findImagenesPorColorById(id).orElse(null);
            imagen = deserializarImagenes(json).get(color.trim().toLowerCase(Locale.ROOT));
        }
        if (imagen == null || imagen.isBlank()) {
            imagen = productos.findImagenById(id).orElseThrow(
                    () -> new RecursoNoEncontradoException("Imagen no encontrada para producto: " + id));
        }
        return ImagenProducto.decodificar(imagen);
    }
    public ProductoResponse crear(ProductoRequest datos) {
        Producto producto = new Producto(datos.nombre().trim(),
                datos.categoria().toLowerCase(Locale.ROOT), datos.descripcion().trim(),
                datos.precio(), unirColores(datos), unirTamanios(datos), datos.imagen().trim(),
                serializarImagenes(datos));
        return aRespuesta(productos.save(producto));
    }
    public ProductoResponse actualizar(Integer id, ProductoRequest datos) {
        Producto producto = obtener(id);
        producto.actualizar(datos.nombre().trim(), datos.categoria().toLowerCase(Locale.ROOT),
                datos.descripcion().trim(), datos.precio(), unirColores(datos),
                unirTamanios(datos), datos.imagen().trim(), serializarImagenes(datos));
        return aRespuesta(productos.save(producto));
    }
    public void eliminar(Integer id) {
        Producto producto = obtener(id);
        if (detalles.existsByProductoId(id)) {
            throw new ConflictoException("El producto hace parte de un pedido.");
        }
        productos.delete(producto);
    }
    public Producto obtener(Integer id) {
        return productos.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
    }
    private String unirColores(ProductoRequest datos) {
        List<String> colores = datos.colores().stream()
                .map(color -> color.toLowerCase(Locale.ROOT)).distinct().toList();
        return String.join(",", colores);
    }
    private String unirTamanios(ProductoRequest datos) {
        return String.join(",", datos.tamanios().stream().distinct().toList());
    }
    private String serializarImagenes(ProductoRequest datos) {
        Map<String, String> imagenes = datos.imagenesPorColor();
        if (imagenes == null || imagenes.isEmpty()) {
            return null;
        }
        List<String> colores = datos.colores().stream()
                .map(color -> color.trim().toLowerCase(Locale.ROOT)).toList();
        Map<String, String> limpias = new LinkedHashMap<>();
        imagenes.forEach((color, imagen) -> {
            if (color == null || imagen == null) {
                return;
            }
            String clave = color.trim().toLowerCase(Locale.ROOT);
            String valor = imagen.trim();
            if (colores.contains(clave) && !valor.isEmpty()) {
                limpias.put(clave, valor);
            }
        });
        if (limpias.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(limpias);
        } catch (Exception error) {
            throw new IllegalArgumentException("No se pudieron guardar las imágenes por color.", error);
        }
    }
    private Map<String, String> deserializarImagenes(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            Map<String, String> imagenes = objectMapper.readValue(
                    json, new TypeReference<Map<String, String>>() {});
            return imagenes == null ? Map.of() : imagenes;
        } catch (Exception error) {
            return Map.of();
        }
    }
    private ProductoResponse aRespuesta(Producto producto) {
        return aRespuesta(producto.getId(), producto.getNombre(), producto.getCategoria(),
                producto.getDescripcion(), producto.getPrecio(), producto.getColores(),
                producto.getTamanos());
    }
    private ProductoResponse aRespuesta(ProductoCatalogoProjection producto) {
        return aRespuesta(producto.getId(), producto.getNombre(), producto.getCategoria(),
                producto.getDescripcion(), producto.getPrecio(), producto.getColores(),
                producto.getTamanos());
    }
    private ProductoResponse aRespuesta(Integer id, String nombre, String categoria,
            String descripcion, BigDecimal precio, String colores, String tamanios) {
        List<String> listaColores = List.of(colores.split(","));
        Map<String, String> imagenes = new LinkedHashMap<>();
        listaColores.forEach(color -> imagenes.put(color, rutaImagen(id, color)));
        return new ProductoResponse(id, nombre, categoria, descripcion, precio,
                listaColores, List.of(tamanios.split(",")), rutaImagen(id, null), imagenes);
    }
    private String rutaImagen(Integer id, String color) {
        String ruta = "/api/productos/" + id + "/imagen";
        if (color != null) {
            ruta += "?color=" + URLEncoder.encode(color, StandardCharsets.UTF_8);
        }
        return ruta;
    }
}