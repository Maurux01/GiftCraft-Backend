package com.giftcraft.giftcraft_api.dto;


import com.giftcraft.giftcraft_api.model.Categoria;

public record CategoriaResponse(Long id, String nombre) {

    public static CategoriaResponse desdeEntidad(Categoria categoria) {
        if (categoria == null) {
            return null;
        }
        return new CategoriaResponse(categoria.getId(), categoria.getNombre());
    }
}
