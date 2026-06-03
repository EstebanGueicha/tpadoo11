package com.emarket.dto;

import com.emarket.model.Pedido;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class PedidoResponse {
    private String              id;
    private LocalDateTime       fecha;
    private String              estadoNombre;
    private String              metodoPagoUsado;
    private double              total;
    private List<PedidoItemResponse> items;
    private String              clienteId;
    private String              clienteNombre;
    private String              clienteEmail;

    public static PedidoResponse from(Pedido p) {
        PedidoResponse r = new PedidoResponse();
        r.id             = p.getId();
        r.fecha          = p.getFecha();
        r.estadoNombre   = p.getNombreEstado();
        r.metodoPagoUsado = p.getMetodoPagoUsado();
        r.total          = p.getTotal();
        r.items          = p.getItems().stream()
                            .map(PedidoItemResponse::from)
                            .collect(Collectors.toList());
        if (p.getCliente() != null) {
            r.clienteId    = p.getCliente().getId();
            r.clienteNombre = p.getCliente().getNombre();
            r.clienteEmail  = p.getCliente().getEmail();
        }
        return r;
    }
}
