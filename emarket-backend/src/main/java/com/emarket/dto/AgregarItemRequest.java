package com.emarket.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AgregarItemRequest {
    @NotBlank
    private String productoId;
    @Min(1)
    private int cantidad;
}
