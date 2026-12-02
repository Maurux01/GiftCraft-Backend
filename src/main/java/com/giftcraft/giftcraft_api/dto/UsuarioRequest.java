package com.giftcraft.giftcraft_api.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record UsuarioRequest(
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Pattern(regexp = "[0-9]{10}",
                message = "debe tener 10 dígitos") String telefono,
        @NotBlank @Email @Size(max = 100) String correo
) {}
