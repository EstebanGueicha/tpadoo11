package com.emarket.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Linea de item dentro de un Pedido (entidad JPA).
 * Desnormaliza nombre y precio para preservar el historico aunque el Producto cambie.
 */
@Entity
@Table(name = "items_pedido")
@Getter
@Setter
public class ItemCarrito {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    private String nombreProducto;
    private double precioUnitario;
    private int cantidad;

    public ItemCarrito() {}

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto       = producto;
        this.nombreProducto = producto.getNombre();
        this.precioUnitario = producto.getPrecio();
        this.cantidad       = cantidad;
    }

    public double subtotal() {
        return precioUnitario * cantidad;
    }
}
