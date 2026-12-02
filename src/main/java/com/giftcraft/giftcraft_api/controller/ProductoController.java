package com.giftcraft.giftcraft_api.controller;

import com.giftcraft.giftcraft_api.dto.ProductoResponse;
import com.giftcraft.giftcraft_api.service.ProductoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }
    @GetMapping
    public List<ProductoResponse> listar() {
        return productoService.listar();
    }
}
