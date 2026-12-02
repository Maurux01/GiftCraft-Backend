package com.giftcraft.giftcraft_api.repository;

import com.giftcraft.giftcraft_api.model.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<DetallePedido, Long> {
}
