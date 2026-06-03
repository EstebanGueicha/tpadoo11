package com.emarket.patron.observer;

import com.emarket.model.Pedido;

/** PATRON OBSERVER — Observador concreto: notificacion por SMS. */
public class SMSNotificacion implements Observer {

    private final String telefono;

    public SMSNotificacion(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public void actualizar(Pedido pedido) {
        System.out.printf("[SMS]   Para: %s | Pedido #%s -> estado: %s%n",
                telefono, pedido.getId().substring(0, 8).toUpperCase(), pedido.getNombreEstado());
    }
}
