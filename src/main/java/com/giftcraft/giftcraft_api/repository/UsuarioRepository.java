package com.giftcraft.giftcraft_api.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.giftcraft.giftcraft_api.model.Usuario;
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    boolean existsByCorreo(String correo);
    boolean existsByCorreoAndIdNot(String correo, Integer id);
}


