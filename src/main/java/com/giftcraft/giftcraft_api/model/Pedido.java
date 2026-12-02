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
@Table(name = "pedidos")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pedido_id")
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private Usuario usuario;
    @Column(name = "ciudad_envio", nullable = false, columnDefinition = "text")
    private String ciudadEnvio;
    @Column(name = "direccion_envio", nullable = false, columnDefinition = "text")
    private String direccionEnvio;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;
    @Column(name = "costo_envio", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoEnvio;
    @Column(name = "total_pedido", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPedido;
    protected Pedido() {
    }
    public Pedido(Usuario usuario, String ciudad, String direccion) {
        this.usuario = usuario;
        actualizarEnvio(ciudad, direccion);
    }
    public void actualizarEnvio(String ciudad, String direccion) {
        this.ciudadEnvio = ciudad;
        this.direccionEnvio = direccion;
    }
    public void asignarTotales(BigDecimal subtotal, BigDecimal costoEnvio) {
        this.subtotal = subtotal;
        this.costoEnvio = costoEnvio;
        this.totalPedido = subtotal.add(costoEnvio);
    }
    public Integer getId() {
        return id;
    }
    public Usuario getUsuario() {
        return usuario;
    }
    public String getCiudadEnvio() {
        return ciudadEnvio;
    }
    public String getDireccionEnvio() {
        return direccionEnvio;
    }
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    public BigDecimal getCostoEnvio() {
        return costoEnvio;
    }
    public BigDecimal getTotalPedido() {
        return totalPedido;
    }
}

