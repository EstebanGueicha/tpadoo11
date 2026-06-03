package com.emarket.patron.observer;

import com.emarket.model.Pedido;

/** PATRON OBSERVER — Observador concreto: notificacion push. */
public class PushNotificacion implements Observer {

    private final String deviceToken;

    public PushNotificacion(String deviceToken) {
        this.deviceToken = deviceToken;
    }

    @Override
    public void actualizar(Pedido pedido) {
        System.out.printf("[PUSH]  Token: %s | Pedido #%s - Nuevo estado: %s%n",
                deviceToken, pedido.getId().substring(0, 8).toUpperCase(), pedido.getNombreEstado());
    }
}
