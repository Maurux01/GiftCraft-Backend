package com.giftcraft.giftcraft_api.model;
import java.math.BigDecimal;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
@Entity
@Table(name = "detalle_pedido")
public class DetallePedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "detalle_id")
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;
    @Column(nullable = false)
    private int cantidad;
    @Column(nullable = false, length = 7)
    private String color;
    @Column(name = "tamano", nullable = false, length = 1)
    private String tamanio;
    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;
    protected DetallePedido() {
    }
    public DetallePedido(Pedido pedido, Producto producto, int cantidad,
                         tring color, String tamanio) {
        this.pedido = pedido;
        this.producto = producto;
        this.cantidad = cantidad;
        this.color = color;
        this.tamanio = tamanio;
        this.precioUnitario = producto.getPrecio();
    }
    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
    public Integer getId() {
        return id;
    }
    public Producto getProducto() {
        return producto;
    }
    public int getCantidad() {
        return cantidad;
    }
    public String getColor() {
        return color;
    }
    public String getTamanio() {
        return tamanio;
    }
    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public Object getNombre() {
        return null;
    }
}