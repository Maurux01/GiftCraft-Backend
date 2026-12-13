package com.giftcraft.giftcraft_api.service;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HttpCraftService {

    private final String url;

    private static final Set<Integer> CODIGOS = Set.of(
            400, 401, 403, 404, 405, 408,
            409, 410, 413, 418, 429, 451,
            500, 501, 502, 503, 504, 507
    );

    public HttpCraftService(
            @Value("${httpcraft.api.url}") String url) {

        this.url = url.replaceAll("/+$", "");
    }

    public String obtenerImagen(int codigo) {

        if (!CODIGOS.contains(codigo)) {
            return null;
        }

        return url + "/" + codigo + ".png";
    }

    /* Consumir imagen desde la API externa */
    public byte[] consultarImagen(int codigo) {

        String direccion = obtenerImagen(codigo);

        if (direccion == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No existe una imagen para este código."
            );
        }

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        RestClient cliente = RestClient.builder()
                .requestFactory(factory)
                .build();

        try {

            byte[] imagen = cliente.get()
                    .uri(direccion)
                    .accept(MediaType.IMAGE_PNG)
                    .retrieve()
                    .body(byte[].class);

            if (imagen == null || imagen.length == 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "La API externa no devolvió una imagen."
                );
            }

            return imagen;

        } catch (RestClientException error) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo consultar HTTP Craft."
            );
        }
    }
}