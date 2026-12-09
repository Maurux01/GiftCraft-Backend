package com.giftcraft.giftcraft_api.service;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.giftcraft.giftcraft_api.dto.LoginRequest;
import com.giftcraft.giftcraft_api.dto.RegistroRequest;
import com.giftcraft.giftcraft_api.dto.TokenResponse;
import com.giftcraft.giftcraft_api.dto.UsuarioRequest;
import com.giftcraft.giftcraft_api.dto.UsuarioResponse;
import com.giftcraft.giftcraft_api.excepction.ConflictoException;
import com.giftcraft.giftcraft_api.excepction.ContrasenaInvalidaException;
import com.giftcraft.giftcraft_api.excepction.CredencialesInvalidasException;
import com.giftcraft.giftcraft_api.excepction.RecursoNoEncontradoException;
import com.giftcraft.giftcraft_api.model.Rol;
import com.giftcraft.giftcraft_api.model.Usuario;
import com.giftcraft.giftcraft_api.repository.PedidoRepository;
import com.giftcraft.giftcraft_api.repository.UsuarioRepository;
@Service
public class UsuarioService {
    private static final String DOMINIO_INSTITUCIONAL = "@giftcraft.com";
    // Solo estos correos institucionales pueden existir y son administradores.
    private static final Set<String> ADMINS_PERMITIDOS = Set.of(
            "mauro@giftcraft.com",
            "alexandra@giftcraft.com",
            "leidy@giftcraft.com",
            "nataliavillalobos@giftcraft.com"
    );
    private final UsuarioRepository usuarios;
    private final PedidoRepository pedidos;
    private final PasswordEncoder codificador;
    private final TokenService tokens;
    public UsuarioService(UsuarioRepository usuarios, PedidoRepository pedidos, PasswordEncoder codificador, TokenService tokens) {
        this.usuarios = usuarios;
        this.pedidos = pedidos;
        this.codificador = codificador;
        this.tokens = tokens;
    }
    public UsuarioResponse registrar(RegistroRequest datos) {
        if (superaLimiteDeBCrypt(datos.contrasena())) {
            throw new ContrasenaInvalidaException();
        }
        String correo = normalizarCorreo(datos.correo());
        validarCorreoPermitido(correo);
        if (usuarios.existsByCorreo(correo)) {
            throw new ConflictoException("El correo ya está registrado.");
        }
        String hash = codificador.encode(datos.contrasena());
        Usuario usuario = new Usuario(datos.nombre().trim(), datos.telefono(), correo, hash,
                rolDe(correo));
        return aRespuesta(usuarios.save(usuario));
    }
    public TokenResponse login(LoginRequest datos) {
        if (superaLimiteDeBCrypt(datos.contrasena())) {
            throw new CredencialesInvalidasException();
        }
        String correo = normalizarCorreo(datos.correo());
        Usuario usuario = usuarios.findByCorreo(correo)
                .orElseThrow(CredencialesInvalidasException::new);
        if (!codificador.matches(datos.contrasena(), usuario.getContrasenaHash())) {
            throw new CredencialesInvalidasException();
        }
        // Defensa extra: un correo institucional no autorizado no puede autenticarse como admin.
        if (correo.endsWith(DOMINIO_INSTITUCIONAL) && !ADMINS_PERMITIDOS.contains(correo)) {
            throw new CredencialesInvalidasException();
        }
        // Sincroniza el rol por si existiera un registro antiguo inconsistente.
        Rol rolEsperado = rolDe(correo);
        if (usuario.getRol() != rolEsperado) {
            usuario.setRol(rolEsperado);
            usuarios.save(usuario);
        }
        return new TokenResponse(tokens.generar(usuario));
    }
    public List<UsuarioResponse> listar(Integer titularId, boolean esAdmin) {
        List<Usuario> visibles = esAdmin ? usuarios.findAll() : List.of(obtener(titularId));
        return visibles.stream().map(this::aRespuesta).toList();
    }
    public UsuarioResponse consultar(Integer id, Integer titularId, boolean esAdmin) {
        verificarAcceso(id, titularId, esAdmin);
        return aRespuesta(obtener(id));
    }
    public UsuarioResponse actualizar(Integer id, Integer titularId, boolean esAdmin,
                                      UsuarioRequest datos) {
        verificarAcceso(id, titularId, esAdmin);
        Usuario usuario = obtener(id);
        String correo = normalizarCorreo(datos.correo());
        validarCorreoPermitido(correo);
        if (usuarios.existsByCorreoAndIdNot(correo, id)) {
            throw new ConflictoException("El correo ya está registrado.");
        }
        usuario.actualizar(datos.nombre().trim(), datos.telefono(), correo);
        // Mantiene el rol consistente con la whitelist (por si cambia el correo).
        usuario.setRol(rolDe(correo));
        return aRespuesta(usuarios.save(usuario));
    }
    public void eliminar(Integer id, Integer titularId, boolean esAdmin) {
        verificarAcceso(id, titularId, esAdmin);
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
    private void verificarAcceso(Integer id, Integer titularId, boolean esAdmin) {
        if (!esAdmin && !id.equals(titularId)) {
            throw new RecursoNoEncontradoException("Usuario no encontrado: " + id);
        }
    }
    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
    private void validarCorreoPermitido(String correo) {
        if (correo.endsWith(DOMINIO_INSTITUCIONAL) && !ADMINS_PERMITIDOS.contains(correo)) {
            throw new ConflictoException("Solo los administradores autorizados pueden usar un correo @giftcraft.com.");
        }
    }
    private Rol rolDe(String correo) {
        return ADMINS_PERMITIDOS.contains(correo) ? Rol.ADMIN : Rol.CLIENTE;
    }
    private boolean superaLimiteDeBCrypt(String contrasena) {
        return contrasena.getBytes(StandardCharsets.UTF_8).length > 72;
    }
    private UsuarioResponse aRespuesta(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getTelefono(),
                usuario.getCorreo(), usuario.getRol());
    }
}