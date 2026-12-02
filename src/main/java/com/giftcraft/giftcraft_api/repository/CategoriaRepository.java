package com.giftcraft.giftcraft_api.repository;

import com.giftcraft.giftcraft_api.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
