package com.emarket.dto;

import com.emarket.model.Producto;
import lombok.Data;

@Data
public class ProductoResponse {
    private String id;
    private String nombre;
    private String descripcion;
    private double precio;
    private int    stock;
    private boolean activo;
    private String categoriaId;
    private String categoriaNombre;

    public static ProductoResponse from(Producto p) {
        ProductoResponse r = new ProductoResponse();
        r.id             = p.getId();
        r.nombre         = p.getNombre();
        r.descripcion    = p.getDescripcion();
        r.precio         = p.getPrecio();
        r.stock          = p.getStock();
        r.activo         = p.isActivo();
        if (p.getCategoria() != null) {
            r.categoriaId     = p.getCategoria().getId();
            r.categoriaNombre = p.getCategoria().getNombre();
        }
        return r;
    }
}
