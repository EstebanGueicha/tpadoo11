package com.emarket.patron.strategy;

/** PATRON STRATEGY — Estrategia concreta: pago via PayPal. */
public class PayPal implements MetodoPago {

    @Override
    public boolean procesarPago(double monto) {
        System.out.printf("[PAGO] Procesando $%,.0f via PayPal%n", monto);
        return true;
    }

    @Override
    public String getNombre() {
        return "PAYPAL";
    }
}
