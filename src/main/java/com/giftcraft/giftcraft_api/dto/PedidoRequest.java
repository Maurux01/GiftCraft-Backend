package com.giftcraft.giftcraft_api.dto;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
public record PedidoRequest(
        @NotNull @Positive Integer usuarioId,
        @NotBlank String ciudadEnvio,
        @NotBlank String direccionEnvio,
        @NotEmpty List<@NotNull @Valid DetallePedidoRequest> detalles
) {}