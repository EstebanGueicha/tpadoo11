package com.emarket.dto;

import com.emarket.model.Usuario;
import lombok.Data;

@Data
public class UsuarioResponse {
    private String id;
    private String nombre;
    private String email;
    private String rol;

    public static UsuarioResponse from(Usuario u) {
        UsuarioResponse r = new UsuarioResponse();
        r.id     = u.getId();
        r.nombre = u.getNombre();
        r.email  = u.getEmail();
        r.rol    = u.getRol();
        return r;
    }
}
