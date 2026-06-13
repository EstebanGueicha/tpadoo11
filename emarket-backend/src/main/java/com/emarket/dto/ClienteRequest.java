package com.emarket.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/** Request de alta/edicion de cliente (ABM admin). */
@Data
public class ClienteRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Email invalido")
    private String email;

    /** Obligatoria en alta; en edicion, si viene vacia no se modifica. */
    private String password;

    /** Canales de notificacion (Observer): EMAIL, SMS, PUSH. */
    private List<String> tiposNotificacion;

    @NotBlank(message = "Falta el adminId")
    private String adminId;
}
