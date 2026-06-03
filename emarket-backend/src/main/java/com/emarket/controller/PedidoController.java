package com.emarket.controller;

import com.emarket.dto.AvanzarEstadoRequest;
import com.emarket.dto.ConfirmarCompraRequest;
import com.emarket.dto.PedidoResponse;
import com.emarket.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping("/confirmar")
    public ResponseEntity<PedidoResponse> confirmar(@Valid @RequestBody ConfirmarCompraRequest req) {
        var pedido = pedidoService.confirmarCompra(req.getClienteId(), req.getMetodoPago());
        return ResponseEntity.status(HttpStatus.CREATED).body(PedidoResponse.from(pedido));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<PedidoResponse>> getMisPedidos(@PathVariable String clienteId) {
        List<PedidoResponse> pedidos = pedidoService.listarPorCliente(clienteId)
                .stream()
                .map(PedidoResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pedidos);
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> getTodos() {
        List<PedidoResponse> pedidos = pedidoService.listarTodos()
                .stream()
                .map(PedidoResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(pedidos);
    }

    @PatchMapping("/{pedidoId}/estado")
    public ResponseEntity<PedidoResponse> avanzarEstado(
            @PathVariable String pedidoId,
            @Valid @RequestBody AvanzarEstadoRequest req) {
        var pedido = pedidoService.avanzarEstado(pedidoId, req.getAdminId());
        return ResponseEntity.ok(PedidoResponse.from(pedido));
    }
}
