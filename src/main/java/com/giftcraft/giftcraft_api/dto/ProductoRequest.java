package com.giftcraft.giftcraft_api.dto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
public record ProductoRequest(
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Pattern(regexp = "(?i)Plantas|Animales",
                message = "debe ser Plantas o Animales") String categoria,
        @NotBlank @Size(max = 100) String descripcion,
        @NotNull @Positive @Digits(integer = 8, fraction = 0,
                message = "debe ser un entero de hasta 8 dígitos") BigDecimal precio,
        @NotEmpty List<@NotNull @Pattern(regexp = "(?i)#[0-9a-f]{6}",
                message = "debe ser un color HEX de 6 dígitos") String> colores,
        @NotEmpty @Size(max = 3) List<@NotNull @Pattern(regexp = "[SML]",
                message = "debe ser S, M o L") String> tamanios,
        @NotBlank String imagen,
        Map<String, String> imagenesPorColor
) {}