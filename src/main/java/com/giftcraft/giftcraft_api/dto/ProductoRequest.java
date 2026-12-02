package com.giftcraft.giftcraft_api.dto;

import com.giftcraft.giftcraft_api.model.Categoria;
import com.giftcraft.giftcraft_api.model.Producto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre no puede pasar de 60 caracteres")
        String nombre,

        String descripcion,

        @Positive(message = "El precio debe ser mayor que cero")
        int precio,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId) {

    public Producto aEntidad(Categoria categoria) {
        Producto producto = new Producto();
        producto.setNombre_producto(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setCategoria(categoria);
        return producto;
    }
}