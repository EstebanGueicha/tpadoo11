package com.emarket.patron.strategy;

/** PATRON STRATEGY — Estrategia concreta: transferencia bancaria. */
public class Transferencia implements MetodoPago {

    @Override
    public boolean procesarPago(double monto) {
        System.out.printf("[PAGO] Procesando transferencia de $%,.0f%n", monto);
        return true;
    }

    @Override
    public String getNombre() {
        return "TRANSFERENCIA";
    }
}
