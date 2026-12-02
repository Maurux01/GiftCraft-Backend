package com.giftcraft.giftcraft_api.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.giftcraft.giftcraft_api.model.Producto;
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
}