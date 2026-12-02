package com.giftcraft.giftcraft_api.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.giftcraft.giftcraft_api.model.DetallePedido;
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {
    List<DetallePedido> findByPedidoIdOrderById(Integer pedidoId);
    boolean existsByProductoId(Integer productoId);
}
