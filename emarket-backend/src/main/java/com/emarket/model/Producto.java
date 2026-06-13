package com.emarket.model;

import com.emarket.exception.EMarketException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Producto del catalogo.
 * GRASP Experto: conoce y gestiona su propio stock.
 */
@Entity
@Table(name = "productos")
@Getter
@Setter
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String nombre;
    private String descripcion;
    private double precio;
    private int stock;

    /**
     * Baja logica: un producto eliminado por el admin se marca inactivo en lugar
     * de borrarse fisicamente, para no romper la integridad de pedidos historicos
     * que lo referencian (ItemCarrito -> Producto).
     */
    @Column(nullable = false)
    private boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    public Producto() {}

    public Producto(String nombre, String descripcion, double precio, int stock, Categoria categoria) {
        this.nombre      = nombre;
        this.descripcion = descripcion;
        this.precio      = precio;
        this.stock       = stock;
        this.categoria   = categoria;
    }

    public boolean verificarStock(int cantidad) {
        return this.stock >= cantidad;
    }

    public void descontarStock(int cantidad) {
        if (!verificarStock(cantidad)) {
            throw new EMarketException("Stock insuficiente para '" + nombre
                    + "'. Disponible: " + stock + ", solicitado: " + cantidad);
        }
        this.stock -= cantidad;
    }
}
