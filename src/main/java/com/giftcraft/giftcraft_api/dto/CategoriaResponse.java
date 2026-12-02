package com.giftcraft.giftcraft_api.dto;


import com.giftcraft.giftcraft_api.model.DetallePedido;

public record CategoriaResponse(Long id, String nombre) {

    public static CategoriaResponse desdeEntidad(DetallePedido categoria) {
        if (categoria == null) {
            return null;
        }
        return new CategoriaResponse(categoria.getId(), categoria.getNombre());
    }
}
