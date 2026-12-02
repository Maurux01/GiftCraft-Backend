package com.giftcraft.giftcraft_api.dto;
import java.math.BigDecimal;
import java.util.List;
public record PedidoResponse(
        Integer id, Integer usuarioId, String ciudadEnvio, String direccionEnvio,
        BigDecimal subtotal, BigDecimal costoEnvio, BigDecimal totalPedido,
        List<DetallePedidoResponse> detalles
) {}