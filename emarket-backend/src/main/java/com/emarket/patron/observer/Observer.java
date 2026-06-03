package com.emarket.patron.observer;

import com.emarket.model.Pedido;

/**
 * PATRON OBSERVER — Interface del observador.
 * Nuevos canales de notificacion se agregan implementando esta interface (OCP).
 */
public interface Observer {
    void actualizar(Pedido pedido);
}
