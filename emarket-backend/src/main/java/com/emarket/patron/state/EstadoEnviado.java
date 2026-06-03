package com.emarket.patron.state;

import com.emarket.model.Pedido;

/** PATRON STATE — Estado concreto: ENVIADO → ENTREGADO. */
public class EstadoEnviado implements EstadoPedido {

    @Override
    public void avanzar(Pedido pedido) {
        System.out.printf("[ESTADO] Pedido #%s: ENVIADO -> ENTREGADO%n",
                pedido.getId().substring(0, 8).toUpperCase());
        pedido.cambiarEstado(new EstadoEntregado());
    }

    @Override
    public String getNombre() {
        return "ENVIADO";
    }
}
