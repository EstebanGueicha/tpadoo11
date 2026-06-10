package com.emarket.dto;

import com.emarket.model.Cliente;
import lombok.Data;

import java.util.List;

@Data
public class ClienteResponse {
    private String id;
    private String nombre;
    private String email;
    private List<String> tiposNotificacion;
    private int cantidadPedidos;

    public static ClienteResponse from(Cliente c, int cantidadPedidos) {
        ClienteResponse r = new ClienteResponse();
        r.id                 = c.getId();
        r.nombre             = c.getNombre();
        r.email              = c.getEmail();
        r.tiposNotificacion  = c.getTiposNotificacion();
        r.cantidadPedidos    = cantidadPedidos;
        return r;
    }
}
