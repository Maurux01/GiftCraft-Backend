package com.giftcraft.giftcraft_api.service;

import com.giftcraft.giftcraft_api.dto.ProductoRequest;
import com.giftcraft.giftcraft_api.dto.ProductoResponse;
import com.giftcraft.giftcraft_api.excepction.RecursoNoEncontradoException;
import com.giftcraft.giftcraft_api.excepction.ReglaDeNegocioException;
import com.giftcraft.giftcraft_api.model.Producto;
import com.giftcraft.giftcraft_api.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {
    private static final int LONGITUD_MAXIMA_NOMBRE=60;
    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }
    public List<ProductoResponse> listar(){
        return productoRepository.findAll().stream().map(ProductoResponse::desdeEntidad).toList();
    }
    public ProductoResponse buscarPorId(Long id) {
        return ProductoResponse.desdeEntidad(productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id)));
    }

    public ProductoResponse crear(ProductoRequest datos) {
        validar(producto);
        producto.setId(null);
        return ProductoResponse.desdeEntidad(productoRepository.save(producto));
    }

    public ProductoResponse actualizar(Long id, ProductoRequest datos) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));

        producto.setNombre_producto(datos.nombre());
        producto.setDescripcion(datos.descripcion());
        producto.setPrecio(datos.precio());
        validar(producto);

        return ProductoResponse.desdeEntidad(productoRepository.save(producto));
    }

    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Producto", id);
        }
        productoRepository.deleteById(id);
    }

    private void validar(Producto producto) {
        if (producto.getNombre_producto() == null || producto.getNombre_producto().isBlank()) {
            throw new ReglaDeNegocioException("El nombre del producto es obligatorio");
        }
        if (producto.getNombre_producto().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new ReglaDeNegocioException("El nombre del producto no puede superar los "
                    + LONGITUD_MAXIMA_NOMBRE + " caracteres");
        }
        if (producto.getPrecio() <= 0) {
            throw new ReglaDeNegocioException("El precio debe ser mayor que cero");
        }
    }
}



