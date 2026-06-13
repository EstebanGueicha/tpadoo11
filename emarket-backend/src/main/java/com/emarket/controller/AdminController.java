package com.emarket.controller;

import com.emarket.dto.*;
import com.emarket.service.CatalogoService;
import com.emarket.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Endpoints del panel de administracion (ABM de productos, categorias y clientes).
 *
 * Todas las operaciones de escritura exigen un adminId valido, que se valida
 * en la capa de servicio (ValidadorRol). En altas/ediciones viaja en el body;
 * en eliminaciones, como query param.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final CatalogoService catalogoService;
    private final ClienteService  clienteService;

    public AdminController(CatalogoService catalogoService, ClienteService clienteService) {
        this.catalogoService = catalogoService;
        this.clienteService  = clienteService;
    }

    // ================= ABM PRODUCTOS =================

    @GetMapping("/productos")
    public ResponseEntity<List<ProductoResponse>> listarProductos() {
        return ResponseEntity.ok(catalogoService.listarProductosAdmin().stream()
                .map(ProductoResponse::from)
                .collect(Collectors.toList()));
    }

    @PostMapping("/productos")
    public ResponseEntity<ProductoResponse> crearProducto(@Valid @RequestBody ProductoRequest req) {
        var producto = catalogoService.crearProducto(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductoResponse.from(producto));
    }

    @PutMapping("/productos/{id}")
    public ResponseEntity<ProductoResponse> editarProducto(@PathVariable String id,
                                                           @Valid @RequestBody ProductoRequest req) {
        return ResponseEntity.ok(ProductoResponse.from(catalogoService.editarProducto(id, req)));
    }

    /** Baja logica: marca inactivo, no borra fisicamente. */
    @DeleteMapping("/productos/{id}")
    public ResponseEntity<ProductoResponse> eliminarProducto(@PathVariable String id,
                                                             @RequestParam String adminId) {
        return ResponseEntity.ok(ProductoResponse.from(catalogoService.eliminarProducto(id, adminId)));
    }

    @PatchMapping("/productos/{id}/reactivar")
    public ResponseEntity<ProductoResponse> reactivarProducto(@PathVariable String id,
                                                              @RequestParam String adminId) {
        return ResponseEntity.ok(ProductoResponse.from(catalogoService.reactivarProducto(id, adminId)));
    }

    // ================= ABM CATEGORIAS =================

    @PostMapping("/categorias")
    public ResponseEntity<CategoriaResponse> crearCategoria(@Valid @RequestBody CategoriaRequest req) {
        var categoria = catalogoService.crearCategoria(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(CategoriaResponse.from(categoria));
    }

    @PutMapping("/categorias/{id}")
    public ResponseEntity<CategoriaResponse> editarCategoria(@PathVariable String id,
                                                             @Valid @RequestBody CategoriaRequest req) {
        return ResponseEntity.ok(CategoriaResponse.from(catalogoService.editarCategoria(id, req)));
    }

    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Map<String, String>> eliminarCategoria(@PathVariable String id,
                                                                 @RequestParam String adminId) {
        catalogoService.eliminarCategoria(id, adminId);
        return ResponseEntity.ok(Map.of("mensaje", "Categoria eliminada"));
    }

    // ================= ABM CLIENTES =================

    @GetMapping("/clientes")
    public ResponseEntity<List<ClienteResponse>> listarClientes() {
        return ResponseEntity.ok(clienteService.listar().stream()
                .map(c -> ClienteResponse.from(c, clienteService.cantidadPedidos(c.getId())))
                .collect(Collectors.toList()));
    }

    @PostMapping("/clientes")
    public ResponseEntity<ClienteResponse> crearCliente(@Valid @RequestBody ClienteRequest req) {
        var cliente = clienteService.crear(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ClienteResponse.from(cliente, 0));
    }

    @PutMapping("/clientes/{id}")
    public ResponseEntity<ClienteResponse> editarCliente(@PathVariable String id,
                                                         @Valid @RequestBody ClienteRequest req) {
        var cliente = clienteService.editar(id, req);
        return ResponseEntity.ok(ClienteResponse.from(cliente, clienteService.cantidadPedidos(id)));
    }

    @DeleteMapping("/clientes/{id}")
    public ResponseEntity<Map<String, String>> eliminarCliente(@PathVariable String id,
                                                               @RequestParam String adminId) {
        clienteService.eliminar(id, adminId);
        return ResponseEntity.ok(Map.of("mensaje", "Cliente eliminado"));
    }
}
