package com.giftcraft.giftcraft_api.controller;


import com.giftcraft.giftcraft_api.dto.CategoriaResponse;
import com.giftcraft.giftcraft_api.excepction.RecursoNoEncontradoException;
import com.giftcraft.giftcraft_api.excepction.ReglaDeNegocioException;
import com.giftcraft.giftcraft_api.model.DetallePedido;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController<CategoriaRepository> {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream()
                .map(CategoriaResponse::desdeEntidad)
                .toList();
    }

    @GetMapping("/{id}")
    public CategoriaResponse buscarPorId(@PathVariable Long id) {
        return CategoriaResponse.desdeEntidad(categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crear(@Valid @RequestBody DetallePedido categoria) {
        if (categoria.getId() != null) {
            throw new ReglaDeNegocioException("No se debe enviar id al crear una categoría");
        }
        return CategoriaResponse.desdeEntidad(categoriaRepository.save(categoria));
    }

    @PutMapping("/{id}")
    public CategoriaResponse actualizar(@PathVariable Long id, @Valid @RequestBody DetallePedido datos) {
        DetallePedido categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
        categoria.setNombre(datos.getNombre());
        return CategoriaResponse.desdeEntidad(categoriaRepository.save(categoria));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Categoría", id);
        }
        categoriaRepository.deleteById(id);
    }
}
