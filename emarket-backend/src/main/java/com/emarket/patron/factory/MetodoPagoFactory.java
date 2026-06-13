package com.emarket.patron.factory;

import com.emarket.exception.EMarketException;
import com.emarket.patron.strategy.MetodoPago;
import com.emarket.patron.strategy.PayPal;
import com.emarket.patron.strategy.TarjetaCredito;
import com.emarket.patron.strategy.Transferencia;

/**
 * PATRON SIMPLE FACTORY — centraliza la creacion de las estrategias de pago.
 *
 * El cliente (PedidoService) no conoce las clases concretas: pide la estrategia
 * por nombre y la factory decide cual instanciar. Si mañana se agrega un nuevo
 * metodo de pago (ej: cripto), solo se modifica esta clase, sin tocar el service
 * (OCP parcial / encapsulamiento de la creacion).
 *
 * Trabaja en conjunto con el PATRON STRATEGY: la factory crea, la estrategia ejecuta.
 */
public final class MetodoPagoFactory {

    private MetodoPagoFactory() {
        // No instanciable: clase utilitaria con metodo de fabrica estatico.
    }

    public static MetodoPago crear(String nombre) {
        if (nombre == null) {
            throw new EMarketException("Debe indicar un metodo de pago.");
        }
        return switch (nombre.toUpperCase()) {
            case "TARJETA"       -> new TarjetaCredito();
            case "PAYPAL"        -> new PayPal();
            case "TRANSFERENCIA" -> new Transferencia();
            default -> throw new EMarketException(
                    "Metodo de pago invalido: " + nombre + ". Use TARJETA, PAYPAL o TRANSFERENCIA.");
        };
    }
}
