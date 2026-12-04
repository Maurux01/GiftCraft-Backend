package com.giftcraft.giftcraft_api.repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.giftcraft.giftcraft_api.model.Pedido;
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    boolean existsByUsuarioId(Integer usuarioId);
    List<Pedido> findByUsuarioId(Integer usuarioId);
    Optional<Pedido> findByIdAndUsuarioId(Integer id, Integer usuarioId);
}