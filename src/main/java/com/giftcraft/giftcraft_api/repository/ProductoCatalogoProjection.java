package com.giftcraft.giftcraft_api.repository;

import java.math.BigDecimal;

public interface ProductoCatalogoProjection {
    Integer getId();
    String getNombre();
    String getCategoria();
    String getDescripcion();
    BigDecimal getPrecio();
    String getColores();
    String getTamanos();
    String getImagen();
    String getImagenesPorColor();
}