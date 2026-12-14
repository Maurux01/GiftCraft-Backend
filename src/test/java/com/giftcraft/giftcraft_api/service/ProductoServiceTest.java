package com.giftcraft.giftcraft_api.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import com.giftcraft.giftcraft_api.dto.ProductoResponse;
import com.giftcraft.giftcraft_api.excepction.RecursoNoEncontradoException;
import com.giftcraft.giftcraft_api.repository.DetallePedidoRepository;
import com.giftcraft.giftcraft_api.repository.ProductoCatalogoProjection;
import com.giftcraft.giftcraft_api.repository.ProductoRepository;

class ProductoServiceTest {
    private final ProductoRepository productos = mock(ProductoRepository.class);
    private final DetallePedidoRepository detalles = mock(DetallePedidoRepository.class);
    private final JsonMapper objectMapper = JsonMapper.builder().build();
    private final ProductoService servicio = new ProductoService(productos, detalles, objectMapper);

    @Test
    void listarDevuelveImagenesBase64SinDecodificarlas() {
        ProductoCatalogoProjection producto = productoCatalogo();
        String imagen = "data:image/png;base64,iVBORw0KGgo=";
        String imagenColor = "data:image/jpeg;base64,/9j/4AAQ";
        when(producto.getImagen()).thenReturn(imagen);
        when(producto.getImagenesPorColor()).thenReturn(
                "{\"#ff0000\":\"" + imagenColor + "\"}");
        when(productos.listarCatalogo()).thenReturn(List.of(producto));

        ProductoResponse respuesta = servicio.listar().getFirst();

        assertEquals(imagen, respuesta.imagen());
        assertEquals(imagenColor, respuesta.imagenesPorColor().get("#ff0000"));
        verify(productos).listarCatalogo();
        verify(productos, never()).findAll();
    }

    @Test
    void consultarProductoInexistenteLanzaError404() {
        when(productos.buscarCatalogoPorId(7)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.consultar(7));
    }

    @Test
    void consultarImagenPorColorObtieneSoloLaVarianteSolicitada() {
        byte[] firmaPng = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10};
        String base64 = Base64.getEncoder().encodeToString(firmaPng);
        when(productos.findImagenesPorColorById(7)).thenReturn(Optional.of(
                "{\"#ff0000\":\"data:image/png;base64," + base64 + "\"}"));

        ImagenProducto imagen = servicio.consultarImagen(7, "#FF0000");

        assertArrayEquals(firmaPng, imagen.contenido());
        verify(productos, never()).findImagenById(7);
    }

    private ProductoCatalogoProjection productoCatalogo() {
        ProductoCatalogoProjection producto = mock(ProductoCatalogoProjection.class);
        when(producto.getId()).thenReturn(7);
        when(producto.getNombre()).thenReturn("Producto de prueba");
        when(producto.getCategoria()).thenReturn("plantas");
        when(producto.getDescripcion()).thenReturn("Descripción");
        when(producto.getPrecio()).thenReturn(BigDecimal.TEN);
        when(producto.getColores()).thenReturn("#ff0000,#00ff00");
        when(producto.getTamanos()).thenReturn("S,M");
        return producto;
    }
}