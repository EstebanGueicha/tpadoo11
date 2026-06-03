package com.emarket.patron.state;

import com.emarket.model.Pedido;
import com.emarket.exception.EMarketException;

/** PATRON STATE — Estado terminal: ENTREGADO. No permite transicion. */
public class EstadoEntregado implements EstadoPedido {

    @Override
    public void avanzar(Pedido pedido) {
        throw new EMarketException("El pedido ya fue entregado, no puede avanzar mas.");
    }

    @Override
    public String getNombre() {
        return "ENTREGADO";
    }
}
