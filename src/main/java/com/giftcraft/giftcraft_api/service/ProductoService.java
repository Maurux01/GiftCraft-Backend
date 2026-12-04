package com.giftcraft.giftcraft_api.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import com.giftcraft.giftcraft_api.dto.ProductoRequest;
import com.giftcraft.giftcraft_api.dto.ProductoResponse;
import com.giftcraft.giftcraft_api.excepction.ConflictoException;
import com.giftcraft.giftcraft_api.excepction.RecursoNoEncontradoException;
import com.giftcraft.giftcraft_api.model.Producto;
import com.giftcraft.giftcraft_api.repository.DetallePedidoRepository;
import com.giftcraft.giftcraft_api.repository.ProductoRepository;

@Service
public class ProductoService {
    private final ProductoRepository productos;
    private final DetallePedidoRepository detalles;

    public ProductoService(ProductoRepository productos, DetallePedidoRepository detalles) {
        this.productos = productos;
        this.detalles = detalles;
    }

    public List<ProductoResponse> listar() {
        return productos.findAll().stream().map(this::aRespuesta).toList();
    }

    public ProductoResponse consultar(Integer id) {
        return aRespuesta(obtener(id));
    }

    public ProductoResponse crear(ProductoRequest datos) {
        Producto producto = new Producto(datos.nombre().trim(),
                datos.categoria().toLowerCase(Locale.ROOT), datos.descripcion().trim(),
                datos.precio(), unirColores(datos), unirTamanios(datos), datos.imagen().trim());
        return aRespuesta(productos.save(producto));
    }

    public ProductoResponse actualizar(Integer id, ProductoRequest datos) {
        Producto producto = obtener(id);
        producto.actualizar(datos.nombre().trim(), datos.categoria().toLowerCase(Locale.ROOT),
                datos.descripcion().trim(), datos.precio(), unirColores(datos),
                unirTamanios(datos), datos.imagen().trim());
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

    private ProductoResponse aRespuesta(Producto producto) {
        return new ProductoResponse(producto.getId(), producto.getNombre(),
                producto.getCategoria(), producto.getDescripcion(), producto.getPrecio(),
                List.of(producto.getColores().split(",")),
                List.of(producto.getTamanos().split(",")), producto.getImagen());
    }
}
