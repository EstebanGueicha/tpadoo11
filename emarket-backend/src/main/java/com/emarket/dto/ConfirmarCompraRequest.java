package com.emarket.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConfirmarCompraRequest {
    @NotBlank
    private String clienteId;
    @NotBlank
    private String metodoPago; // "TARJETA" | "PAYPAL" | "TRANSFERENCIA"
}
