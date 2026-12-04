package com.giftcraft.giftcraft_api.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record LoginRequest(
        @NotBlank @Email @Size(max = 100) String correo,
        @NotBlank @Size(max = 72) String contrasena
) {}