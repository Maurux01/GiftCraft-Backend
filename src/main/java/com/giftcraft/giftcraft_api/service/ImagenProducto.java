package com.giftcraft.giftcraft_api.service;

import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;

public record ImagenProducto(byte[] contenido, MediaType tipoContenido) {
    private static final MediaType PNG = MediaType.valueOf("image/png");
    private static final MediaType JPEG = MediaType.valueOf("image/jpeg");
    private static final MediaType GIF = MediaType.valueOf("image/gif");
    public static ImagenProducto decodificar(String valor) {
        String base64 = valor == null ? "" : valor.trim();
        MediaType tipoDeclarado = null;
        if (base64.startsWith("data:")) {
            int separador = base64.indexOf(',');
            if (separador < 0) {
                throw imagenNoValida();
            }
            String[] metadata = base64.substring(5, separador).split(";");
            if (metadata.length < 2 || !"base64".equalsIgnoreCase(metadata[1])) {
                throw imagenNoValida();
            }
            try {
                tipoDeclarado = MediaType.valueOf(metadata[0]);
            } catch (IllegalArgumentException error) {
                throw imagenNoValida();
            }
            if (!esTipoPermitido(tipoDeclarado)) {
                throw imagenNoValida();
            }
            base64 = base64.substring(separador + 1);
        }

        byte[] bytes;
        try {
            bytes = Base64.getMimeDecoder().decode(base64);
        } catch (IllegalArgumentException error) {
            throw imagenNoValida();
        }
        if (bytes.length == 0) {
            throw imagenNoValida();
        }

        MediaType tipo = detectarTipo(bytes);
        if (tipo == null || (tipoDeclarado != null
                && !tipoDeclarado.getSubtype().equalsIgnoreCase(tipo.getSubtype()))) {
            throw imagenNoValida();
        }
        return new ImagenProducto(bytes, tipo);
    }

    private static MediaType detectarTipo(byte[] bytes) {
        if (bytes.length >= 8 && (bytes[0] & 0xff) == 0x89
                && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G') {
            return PNG;
        }
        if (bytes.length >= 3 && (bytes[0] & 0xff) == 0xff
                && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff) {
            return JPEG;
        }
        if (bytes.length >= 6 && bytes[0] == 'G' && bytes[1] == 'I'
                && bytes[2] == 'F' && bytes[3] == '8') {
            return GIF;
        }
        if (bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I'
                && bytes[2] == 'F' && bytes[3] == 'F' && bytes[8] == 'W'
                && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return MediaType.valueOf("image/webp");
        }
        if (bytes.length >= 12 && bytes[4] == 'f' && bytes[5] == 't'
                && bytes[6] == 'y' && bytes[7] == 'p'
                && bytes[8] == 'a' && bytes[9] == 'v' && bytes[10] == 'i'
                && (bytes[11] == 'f' || bytes[11] == 's')) {
            return MediaType.valueOf("image/avif");
        }
        return null;
    }

    private static boolean esTipoPermitido(MediaType tipo) {
        if (!"image".equalsIgnoreCase(tipo.getType())) {
            return false;
        }
        return switch (tipo.getSubtype().toLowerCase(java.util.Locale.ROOT)) {
            case "png", "jpeg", "gif", "webp", "avif" -> true;
            default -> false;
        };
    }

    private static ResponseStatusException imagenNoValida() {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                "La imagen almacenada no tiene un formato Base64 compatible.");
    }
}