package com.emarket.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegistroRequest {
    @NotBlank
    private String nombre;
    @Email @NotBlank
    private String email;
    @NotBlank
    private String password;
    @NotBlank
    private String rol;
}
