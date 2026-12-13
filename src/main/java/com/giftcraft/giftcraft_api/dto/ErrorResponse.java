package com.giftcraft.giftcraft_api.dto;

import java.util.Map;

public record ErrorResponse(

        int estado,
        String mensaje,
        Map<String, String> campos,
        String imagen

) {

    public static ErrorResponse de(
            int estado,
            String mensaje,
            Map<String, String> campos,
            String imagen) {

        return new ErrorResponse(
                estado,
                mensaje,
                campos,
                imagen
        );
    }
}