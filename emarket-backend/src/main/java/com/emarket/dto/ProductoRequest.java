package com.emarket.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/** Request de alta/edicion de producto (ABM admin). */
@Data
public class ProductoRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String descripcion;

    @Positive(message = "El precio debe ser mayor a 0")
    private double precio;

    @Min(value = 0, message = "El stock no puede ser negativo")
    private int stock;

    @NotBlank(message = "La categoria es obligatoria")
    private String categoriaId;

    @NotBlank(message = "Falta el adminId")
    private String adminId;
}
