package com.emarket.patron.state;

import com.emarket.model.Pedido;

/** PATRON STATE — Estado concreto: PAGADO → ENVIADO. */
public class EstadoPagado implements EstadoPedido {

    @Override
    public void avanzar(Pedido pedido) {
        System.out.printf("[ESTADO] Pedido #%s: PAGADO -> ENVIADO%n",
                pedido.getId().substring(0, 8).toUpperCase());
        pedido.cambiarEstado(new EstadoEnviado());
    }

    @Override
    public String getNombre() {
        return "PAGADO";
    }
}
