package com.emarket.patron.strategy;

/** PATRON STRATEGY — Estrategia concreta: pago con tarjeta de credito. */
public class TarjetaCredito implements MetodoPago {

    @Override
    public boolean procesarPago(double monto) {
        System.out.printf("[PAGO] Procesando $%,.0f con Tarjeta de Credito%n", monto);
        return true;
    }

    @Override
    public String getNombre() {
        return "TARJETA";
    }
}
