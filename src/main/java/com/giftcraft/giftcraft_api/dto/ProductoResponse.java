package com.giftcraft.giftcraft_api.dto;

import com.giftcraft.giftcraft_api.model.Producto;

public record ProductoResponse(Long id_producto, String nombre_producto, String categoria, String descripcion, double precio, String tamanos, String colores, String imagen)  {
    public static ProductoResponse desdeEntidad(Producto producto) {
        if (producto == null) {
            return null;
        }
        return new ProductoResponse(
                producto.getId_producto(),
                producto.getNombre_producto(),
                producto.getCategoria(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getTamanos(),
                producto.getColores(),
                producto.getImagen());
    }
}
