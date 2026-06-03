package com.emarket.patron.strategy;

/**
 * PATRON STRATEGY — Interface del metodo de pago.
 * Permite intercambiar el algoritmo de pago sin modificar el codigo que lo usa (OCP).
 */
public interface MetodoPago {
    boolean procesarPago(double monto);
    String getNombre();
}
