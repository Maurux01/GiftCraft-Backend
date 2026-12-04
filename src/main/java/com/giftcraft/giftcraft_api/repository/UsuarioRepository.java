package com.giftcraft.giftcraft_api.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.giftcraft.giftcraft_api.model.Usuario;
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
    boolean existsByCorreoAndIdNot(String correo, Integer id);
}


