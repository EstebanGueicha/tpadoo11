package com.emarket.patron.state;

import com.emarket.model.Pedido;

/**
 * PATRON STATE — Interface del estado del pedido.
 * Cada implementacion encapsula el comportamiento de un estado y la logica de transicion,
 * eliminando condicionales del contexto (Pedido) y facilitando nuevos estados (OCP).
 */
public interface EstadoPedido {
    void avanzar(Pedido pedido);
    String getNombre();
}
