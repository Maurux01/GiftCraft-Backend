package com.giftcraft.giftcraft_api.repository;

import com.giftcraft.giftcraft_api.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto,Long> {
//    default List<Producto> BuscarTodos() {
//        return findAll();
//    }
}
