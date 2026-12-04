package com.giftcraft.giftcraft_api.dto;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
public record PedidoRequest(
        @NotBlank String ciudadEnvio,
        @NotBlank String direccionEnvio,
        @NotEmpty List<@NotNull @Valid DetallePedidoRequest> detalles
) {}

