package com.giftcraft.giftcraft_api.dto;
import jakarta.validation.constraints.NotBlank;
public record EnvioRequest(
        @NotBlank String ciudadEnvio,
        @NotBlank String direccionEnvio
) {}