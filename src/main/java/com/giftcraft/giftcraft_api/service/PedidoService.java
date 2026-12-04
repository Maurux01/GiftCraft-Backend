package com.giftcraft.giftcraft_api.service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.giftcraft.giftcraft_api.dto.DetallePedidoRequest;
import com.giftcraft.giftcraft_api.dto.DetallePedidoResponse;
import com.giftcraft.giftcraft_api.dto.EnvioRequest;
import com.giftcraft.giftcraft_api.dto.PedidoRequest;
import com.giftcraft.giftcraft_api.dto.PedidoResponse;
import com.giftcraft.giftcraft_api.excepction.PedidoInvalidoException;
import com.giftcraft.giftcraft_api.excepction.RecursoNoEncontradoException;
import com.giftcraft.giftcraft_api.model.DetallePedido;
import com.giftcraft.giftcraft_api.model.Pedido;
import com.giftcraft.giftcraft_api.model.Producto;
import com.giftcraft.giftcraft_api.model.Usuario;
import com.giftcraft.giftcraft_api.repository.DetallePedidoRepository;
import com.giftcraft.giftcraft_api.repository.PedidoRepository;
@Service
@Transactional(readOnly = true)
public class PedidoService {
    private static final BigDecimal COSTO_ENVIO = BigDecimal.valueOf(12000);
    private static final BigDecimal LIMITE_MONTO = BigDecimal.valueOf(100000000);
    private final PedidoRepository pedidos;
    private final DetallePedidoRepository detalles;
    private final UsuarioService usuarios;
    private final ProductoService productos;
    public PedidoService(PedidoRepository pedidos, DetallePedidoRepository detalles,
                         UsuarioService usuarios, ProductoService productos) {
        this.pedidos = pedidos;
        this.detalles = detalles;
        this.usuarios = usuarios;
        this.productos = productos;
    }
    public List<PedidoResponse> listar(Integer usuarioId, boolean esAdmin) {
        List<Pedido> visibles = esAdmin ? pedidos.findAll() : pedidos.findByUsuarioId(usuarioId);
        return visibles.stream()
                .map(pedido -> aRespuesta(pedido, detallesDe(pedido))).toList();
    }
    public PedidoResponse consultar(Integer id, Integer usuarioId, boolean esAdmin) {
        Optional<Pedido> encontrado = esAdmin
                ? pedidos.findById(id)
                : pedidos.findByIdAndUsuarioId(id, usuarioId);
        Pedido pedido = encontrado.orElseThrow(() -> pedidoNoEncontrado(id));
        return aRespuesta(pedido, detallesDe(pedido));
    }
    @Transactional
    public PedidoResponse crear(Integer usuarioId, PedidoRequest datos) {
        Usuario usuario = usuarios.obtener(usuarioId);
        Pedido pedido = new Pedido(usuario, datos.ciudadEnvio().trim(),
                datos.direccionEnvio().trim());
        List<DetallePedido> renglones = prepararDetalles(pedido, datos.detalles());
        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetallePedido renglon : renglones) {
            subtotal = subtotal.add(renglon.getSubtotal());
        }
        if (subtotal.add(COSTO_ENVIO).compareTo(LIMITE_MONTO) >= 0) {
            throw new PedidoInvalidoException("El total excede la capacidad de la columna.");
        }
        pedido.asignarTotales(subtotal, COSTO_ENVIO);
        Pedido guardado = pedidos.save(pedido);
        return aRespuesta(guardado, detalles.saveAll(renglones));
    }
    @Transactional
    public PedidoResponse actualizarEnvio(Integer id, Integer usuarioId, EnvioRequest datos) {
        Pedido pedido = pedidoDelUsuario(id, usuarioId);
        pedido.actualizarEnvio(datos.ciudadEnvio().trim(), datos.direccionEnvio().trim());
        Pedido guardado = pedidos.save(pedido);
        return aRespuesta(guardado, detallesDe(guardado));
    }
    @Transactional
    public void eliminar(Integer id, Integer usuarioId) {
        Pedido pedido = pedidoDelUsuario(id, usuarioId);
        detalles.deleteAll(detallesDe(pedido));
        pedidos.delete(pedido);
    }
    private List<DetallePedido> prepararDetalles(
            Pedido pedido, List<DetallePedidoRequest> datos) {
        List<DetallePedido> renglones = new ArrayList<>();
        Set<String> variantes = new HashSet<>();
        for (DetallePedidoRequest linea : datos) {
            Producto producto = productos.obtener(linea.productoId());
            String color = linea.color().toLowerCase(Locale.ROOT);
            String tamanio = linea.tamanio();
            verificarVariante(producto, color, tamanio);
            String clave = producto.getId() + "/" + color + "/" + tamanio;
            if (!variantes.add(clave)) {
                throw new PedidoInvalidoException("Suma las cantidades de la misma variante.");
            }
            renglones.add(new DetallePedido(pedido, producto, linea.cantidad(), color, tamanio));
        }
        return renglones;
    }
    private void verificarVariante(Producto producto, String color, String tamanio) {
        List<String> colores = List.of(producto.getColores().split(","));
        List<String> tamanios = List.of(producto.getTamanos().split(","));
        if (!colores.contains(color) || !tamanios.contains(tamanio)) {
            throw new PedidoInvalidoException("Variante no disponible: " + producto.getId());
        }
    }
    private List<DetallePedido> detallesDe(Pedido pedido) {
        return detalles.findByPedidoIdOrderById(pedido.getId());
    }
    private Pedido pedidoDelUsuario(Integer id, Integer usuarioId) {
        return pedidos.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> pedidoNoEncontrado(id));
    }
    private RecursoNoEncontradoException pedidoNoEncontrado(Integer id) {
        return new RecursoNoEncontradoException("Pedido no encontrado: " + id);
    }
    private PedidoResponse aRespuesta(Pedido pedido, List<DetallePedido> renglones) {
        List<DetallePedidoResponse> respuesta = renglones.stream().map(detalle ->
                new DetallePedidoResponse(detalle.getId(), detalle.getProducto().getId(),
                        detalle.getCantidad(), detalle.getColor(), detalle.getTamanio(),
                        detalle.getPrecioUnitario(), detalle.getSubtotal())).toList();
        return new PedidoResponse(pedido.getId(), pedido.getUsuario().getId(),
                pedido.getCiudadEnvio(), pedido.getDireccionEnvio(), pedido.getSubtotal(),
                pedido.getCostoEnvio(), pedido.getTotalPedido(), respuesta);
    }
}