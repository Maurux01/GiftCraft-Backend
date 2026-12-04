package com.giftcraft.giftcraft_api.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
public record DetallePedidoRequest(
        @NotNull @Positive Integer productoId,
        @NotNull @Positive Integer cantidad,
        @NotBlank @Pattern(regexp = "(?i)#[0-9a-f]{6}") String color,
        @NotBlank @Pattern(regexp = "[SML]") String tamanio
) {}
