package com.emarket.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AvanzarEstadoRequest {
    @NotBlank
    private String adminId;
}
