package com.giftcraft.giftcraft_api.controller;

import com.giftcraft.giftcraft_api.service.HttpCraftService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/errores")
public class HttpCraftController {

    private final HttpCraftService servicio;

    public HttpCraftController(HttpCraftService servicio) {
        this.servicio = servicio;
    }

    @GetMapping(
            value = "/{codigo}/imagen",
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public ResponseEntity<byte[]> consultarImagen(
            @PathVariable int codigo) {

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(servicio.consultarImagen(codigo));
    }
}