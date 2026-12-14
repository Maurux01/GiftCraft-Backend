package com.giftcraft.giftcraft_api.dto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
public record ProductoResponse(
        Integer id, String nombre, String categoria, String descripcion, BigDecimal precio,
        List<String> colores, List<String> tamanios, String imagen,
        Map<String, String> imagenesPorColor
) {}