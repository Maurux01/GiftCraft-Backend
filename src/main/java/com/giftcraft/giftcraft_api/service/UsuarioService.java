package com.giftcraft.giftcraft_api.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import com.giftcraft.giftcraft_api.dto.UsuarioRequest;
import com.giftcraft.giftcraft_api.dto.UsuarioResponse;
import com.giftcraft.giftcraft_api.excepction.ConflictoException;
import com.giftcraft.giftcraft_api.excepction.RecursoNoEncontradoException;
import com.giftcraft.giftcraft_api.model.Usuario;
import com.giftcraft.giftcraft_api.repository.PedidoRepository;
import com.giftcraft.giftcraft_api.repository.UsuarioRepository;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;

    public UsuarioService(UsuarioRepository usuarios, PedidoRepository pedidos) {
        this.usuarios = usuarios;
        this.pedidos = pedidos;
    }

    public List<UsuarioResponse> listar() {
        return usuarios.findAll().stream().map(this::aRespuesta).toList();
    }

    public UsuarioResponse consultar(Integer id) {
        return aRespuesta(obtener(id));
    }
    public UsuarioResponse login(String correo) {
        String normalizado = normalizarCorreo(correo);
        return usuarios.findByCorreo(normalizado)
                .map(this::aRespuesta)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Correo no registrado: " + normalizado));
    }
    public UsuarioResponse crear(UsuarioRequest datos) {
        String correo = normalizarCorreo(datos.correo());
        if (usuarios.existsByCorreo(correo)) {
            throw new ConflictoException("El correo ya está registrado.");
        }
        Usuario usuario = new Usuario(datos.nombre().trim(), datos.telefono(), correo);
        return aRespuesta(usuarios.save(usuario));
    }

    public UsuarioResponse actualizar(Integer id, UsuarioRequest datos) {
        Usuario usuario = obtener(id);
        String correo = normalizarCorreo(datos.correo());
        if (usuarios.existsByCorreoAndIdNot(correo, id)) {
            throw new ConflictoException("El correo ya está registrado.");
        }
        usuario.actualizar(datos.nombre().trim(), datos.telefono(), correo);
        return aRespuesta(usuarios.save(usuario));
    }

    public void eliminar(Integer id) {
        Usuario usuario = obtener(id);
        if (pedidos.existsByUsuarioId(id)) {
            throw new ConflictoException("El usuario tiene pedidos registrados.");
        }
        usuarios.delete(usuario);
    }

    public Usuario obtener(Integer id) {
        return usuarios.findById(id).orElseThrow(
                () -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    private UsuarioResponse aRespuesta(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(),
                usuario.getTelefono(), usuario.getCorreo());
    }
}