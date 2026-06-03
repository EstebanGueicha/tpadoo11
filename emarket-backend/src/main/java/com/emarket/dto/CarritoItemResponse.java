package com.emarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CarritoItemResponse {
    private String productoId;
    private String nombreProducto;
    private double precioUnitario;
    private int    cantidad;
    private double subtotal;
}
