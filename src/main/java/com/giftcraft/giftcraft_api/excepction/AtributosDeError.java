package com.giftcraft.giftcraft_api.excepction;

import java.util.LinkedHashMap;
import java.util.Map;

import com.giftcraft.giftcraft_api.service.HttpCraftService;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;



@Component
public class AtributosDeError extends DefaultErrorAttributes {

    private final HttpCraftService httpCraft;

    public AtributosDeError(HttpCraftService httpCraft) {
        this.httpCraft = httpCraft;
    }

    @Override
    public Map<String, Object> getErrorAttributes(
            WebRequest request,
            ErrorAttributeOptions options) {

        Map<String, Object> atributos = new LinkedHashMap<>(
                super.getErrorAttributes(request, options)
        );

        Object status = atributos.get("status");

        if (status instanceof Number numero) {

            int codigo = numero.intValue();

            atributos.put("estado", codigo);
            atributos.put("imagen",
                    httpCraft.obtenerImagen(codigo));

            atributos.put("mensaje",
                    codigo >= 500
                            ? "Ocurrió un error en el servidor."
                            : atributos.getOrDefault(
                            "error", "Ocurrió un error."
                    ));

            atributos.put("campos", Map.of());
        }

        return atributos;
    }
}