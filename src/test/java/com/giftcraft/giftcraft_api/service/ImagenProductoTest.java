package com.giftcraft.giftcraft_api.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class ImagenProductoTest {
    private static final byte[] FIRMA_PNG = {
            (byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10
    };

    @Test
    void decodificaDataUriPng() {
        String base64 = Base64.getEncoder().encodeToString(FIRMA_PNG);

        ImagenProducto imagen = ImagenProducto.decodificar("data:image/png;base64," + base64);

        assertArrayEquals(FIRMA_PNG, imagen.contenido());
        assertEquals("image/png", imagen.tipoContenido().toString());
    }

    @Test
    void detectaFormatoEnBase64SinPrefijo() {
        String base64 = Base64.getEncoder().encodeToString(FIRMA_PNG);

        ImagenProducto imagen = ImagenProducto.decodificar(base64);

        assertEquals("image/png", imagen.tipoContenido().toString());
    }

    @Test
    void rechazaContenidoQueNoEsUnaImagenPermitida() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> ImagenProducto.decodificar(Base64.getEncoder().encodeToString(
                        "no es una imagen".getBytes(java.nio.charset.StandardCharsets.UTF_8))));

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, error.getStatusCode());
    }
}