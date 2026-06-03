package com.emarket.patron.state;

import com.emarket.model.Pedido;

/** PATRON STATE — Estado concreto: PENDIENTE → PAGADO. */
public class EstadoPendiente implements EstadoPedido {

    @Override
    public void avanzar(Pedido pedido) {
        System.out.printf("[ESTADO] Pedido #%s: PENDIENTE -> PAGADO%n",
                pedido.getId().substring(0, 8).toUpperCase());
        pedido.cambiarEstado(new EstadoPagado());
    }

    @Override
    public String getNombre() {
        return "PENDIENTE";
    }
}
