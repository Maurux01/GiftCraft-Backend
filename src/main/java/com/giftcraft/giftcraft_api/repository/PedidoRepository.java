package com.giftcraft.giftcraft_api.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.giftcraft.giftcraft_api.model.Pedido;
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    boolean existsByUsuarioId(Integer usuarioId);
}
