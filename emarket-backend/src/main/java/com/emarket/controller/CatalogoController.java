package com.emarket.controller;

import com.emarket.dto.CategoriaResponse;
import com.emarket.dto.ProductoResponse;
import com.emarket.service.CatalogoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/productos")
    public ResponseEntity<List<ProductoResponse>> getProductos(
            @RequestParam(required = false, defaultValue = "") String nombre) {
        List<ProductoResponse> productos = catalogoService.listarProductos(nombre)
                .stream()
                .map(ProductoResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/categorias")
    public ResponseEntity<List<CategoriaResponse>> getCategorias() {
        List<CategoriaResponse> categorias = catalogoService.listarCategorias()
                .stream()
                .map(CategoriaResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/categorias/{nombreCategoria}/productos")
    public ResponseEntity<List<ProductoResponse>> getProductosPorCategoria(
            @PathVariable String nombreCategoria) {
        List<ProductoResponse> productos = catalogoService.productosPorCategoria(nombreCategoria)
                .stream()
                .map(ProductoResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/categorias/id/{categoriaId}/productos")
    public ResponseEntity<List<ProductoResponse>> getProductosPorCategoriaId(
            @PathVariable String categoriaId) {
        List<ProductoResponse> productos = catalogoService.productosPorCategoriaId(categoriaId)
                .stream()
                .map(ProductoResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(productos);
    }
}
