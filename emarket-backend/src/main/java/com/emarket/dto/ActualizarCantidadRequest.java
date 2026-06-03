package com.emarket.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ActualizarCantidadRequest {
    @Min(1)
    private int cantidad;
}
