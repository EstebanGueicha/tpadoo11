package com.emarket.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Request de alta/edicion de categoria (ABM admin). */
@Data
public class CategoriaRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    /** ID de la categoria padre. Null = categoria raiz. */
    private String parentId;

    @NotBlank(message = "Falta el adminId")
    private String adminId;
}
