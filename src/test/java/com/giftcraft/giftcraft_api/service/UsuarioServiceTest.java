package com.giftcraft.giftcraft_api.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.giftcraft.giftcraft_api.dto.RegistroRequest;
import com.giftcraft.giftcraft_api.dto.UsuarioResponse;
import com.giftcraft.giftcraft_api.excepction.RecursoNoEncontradoException;
import com.giftcraft.giftcraft_api.model.Rol;
import com.giftcraft.giftcraft_api.model.Usuario;
import com.giftcraft.giftcraft_api.repository.PedidoRepository;
import com.giftcraft.giftcraft_api.repository.UsuarioRepository;
class UsuarioServiceTest {
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final PedidoRepository pedidos = mock(PedidoRepository.class);
    private final PasswordEncoder codificador = mock(PasswordEncoder.class);
    private final TokenService tokens = mock(TokenService.class);
    private final UsuarioService servicio =
            new UsuarioService(usuarios, pedidos, codificador, tokens);
    @Test
    void adminPuedeConsultarCualquierUsuario() {
        Usuario usuario = usuario(2);
        when(usuarios.findById(2)).thenReturn(Optional.of(usuario));
        UsuarioResponse respuesta = servicio.consultar(2, 1, true);
        assertEquals(Integer.valueOf(2), respuesta.id());
    }
    @Test
    void clienteNoPuedeConsultarOtroUsuario() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.consultar(2, 1, false));
    }
    @Test
    void adminListaTodosLosUsuariosYClienteSoloElPropio() {
        Usuario primero = usuario(1);
        Usuario segundo = usuario(2);
        when(usuarios.findAll()).thenReturn(List.of(primero, segundo));
        when(usuarios.findById(1)).thenReturn(Optional.of(primero));
        assertEquals(2, servicio.listar(1, true).size());
        assertEquals(1, servicio.listar(1, false).size());
    }
    @Test
    void adminPuedeEliminarCualquierUsuarioSinPedidos() {
        Usuario usuario = usuario(2);
        when(usuarios.findById(2)).thenReturn(Optional.of(usuario));
        when(pedidos.existsByUsuarioId(2)).thenReturn(false);
        servicio.eliminar(2, 1, true);
        verify(usuarios).delete(usuario);
    }
    @Test
    void clienteNoPuedeEliminarOtroUsuario() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.eliminar(2, 1, false));
        verify(usuarios, never()).delete(org.mockito.ArgumentMatchers.any());
    }
    @Test
    void registroConDominioGiftcraftAsignaAdmin() {
        when(codificador.encode("clave-segura")).thenReturn("hash");
        when(usuarios.existsByCorreo("mauro@giftcraft.com")).thenReturn(false);
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        UsuarioResponse respuesta = servicio.registrar(
                new RegistroRequest("Mauro", "3001234567", "Mauro@GiftCraft.com", "clave-segura"));
        assertEquals(Rol.ADMIN, respuesta.rol());
        assertEquals("mauro@giftcraft.com", respuesta.correo());
    }
    @Test
    void registroConOtroDominioAsignaCliente() {
        when(codificador.encode("clave-segura")).thenReturn("hash");
        when(usuarios.existsByCorreo("ana@gmail.com")).thenReturn(false);
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
        UsuarioResponse respuesta = servicio.registrar(
                new RegistroRequest("Ana", "3001234567", "ana@gmail.com", "clave-segura"));
        assertEquals(Rol.CLIENTE, respuesta.rol());
    }
    private Usuario usuario(Integer id) {
        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(id);
        when(usuario.getNombre()).thenReturn("Usuario " + id);
        when(usuario.getTelefono()).thenReturn("3000000000");
        when(usuario.getCorreo()).thenReturn("usuario" + id + "@example.com");
        when(usuario.getRol()).thenReturn(Rol.CLIENTE);
        return usuario;
    }
}
