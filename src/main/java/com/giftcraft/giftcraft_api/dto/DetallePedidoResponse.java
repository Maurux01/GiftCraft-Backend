package com.giftcraft.giftcraft_api.dto;
import java.math.BigDecimal;
public record DetallePedidoResponse(
        Integer id, Integer productoId, int cantidad, String color, String tamanio,
        BigDecimal precioUnitario, BigDecimal subtotal
) {}