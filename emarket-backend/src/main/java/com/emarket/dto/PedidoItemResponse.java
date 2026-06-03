package com.emarket.dto;

import com.emarket.model.ItemCarrito;
import lombok.Data;

@Data
public class PedidoItemResponse {
    private String nombreProducto;
    private double precioUnitario;
    private int    cantidad;
    private double subtotal;

    public static PedidoItemResponse from(ItemCarrito item) {
        PedidoItemResponse r = new PedidoItemResponse();
        r.nombreProducto = item.getNombreProducto();
        r.precioUnitario = item.getPrecioUnitario();
        r.cantidad       = item.getCantidad();
        r.subtotal       = item.subtotal();
        return r;
    }
}
