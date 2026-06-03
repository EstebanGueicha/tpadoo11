package com.emarket.patron.observer;

import com.emarket.model.Pedido;

/** PATRON OBSERVER — Observador concreto: notificacion por email. */
public class EmailNotificacion implements Observer {

    private final String emailDestino;

    public EmailNotificacion(String emailDestino) {
        this.emailDestino = emailDestino;
    }

    @Override
    public void actualizar(Pedido pedido) {
        System.out.printf("[EMAIL] Para: %s | Pedido #%s cambio a: %s%n",
                emailDestino, pedido.getId().substring(0, 8).toUpperCase(), pedido.getNombreEstado());
    }
}
