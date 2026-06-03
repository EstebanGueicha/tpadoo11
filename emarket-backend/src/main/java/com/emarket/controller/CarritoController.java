package com.emarket.controller;

import com.emarket.dto.ActualizarCantidadRequest;
import com.emarket.dto.AgregarItemRequest;
import com.emarket.dto.CarritoResponse;
import com.emarket.service.CarritoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping("/{clienteId}")
    public ResponseEntity<CarritoResponse> getCarrito(@PathVariable String clienteId) {
        return ResponseEntity.ok(carritoService.getCarrito(clienteId));
    }

    @PostMapping("/{clienteId}/items")
    public ResponseEntity<CarritoResponse> agregarItem(
            @PathVariable String clienteId,
            @Valid @RequestBody AgregarItemRequest req) {
        return ResponseEntity.ok(
                carritoService.agregarItem(clienteId, req.getProductoId(), req.getCantidad()));
    }

    @PutMapping("/{clienteId}/items/{productoId}")
    public ResponseEntity<CarritoResponse> actualizarCantidad(
            @PathVariable String clienteId,
            @PathVariable String productoId,
            @Valid @RequestBody ActualizarCantidadRequest req) {
        return ResponseEntity.ok(
                carritoService.actualizarCantidad(clienteId, productoId, req.getCantidad()));
    }

    @DeleteMapping("/{clienteId}/items/{productoId}")
    public ResponseEntity<CarritoResponse> eliminarItem(
            @PathVariable String clienteId,
            @PathVariable String productoId) {
        return ResponseEntity.ok(carritoService.eliminarItem(clienteId, productoId));
    }

    @DeleteMapping("/{clienteId}")
    public ResponseEntity<CarritoResponse> vaciarCarrito(@PathVariable String clienteId) {
        return ResponseEntity.ok(carritoService.vaciar(clienteId));
    }
}
