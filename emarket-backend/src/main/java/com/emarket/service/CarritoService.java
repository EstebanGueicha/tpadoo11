package com.emarket.service;

import com.emarket.dto.CarritoItemResponse;
import com.emarket.dto.CarritoResponse;
import com.emarket.exception.EMarketException;
import com.emarket.model.Producto;
import com.emarket.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Gestiona los carritos de compra en memoria.
 * Map<clienteId, Map<productoId, cantidad>>
 */
@Service
public class CarritoService {

    private final Map<String, Map<String, Integer>> carritos = new ConcurrentHashMap<>();
    private final ProductoRepository productoRepository;

    public CarritoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public CarritoResponse getCarrito(String clienteId) {
        Map<String, Integer> items = carritos.getOrDefault(clienteId, Map.of());
        return construirRespuesta(clienteId, items);
    }

    public CarritoResponse agregarItem(String clienteId, String productoId, int cantidad) {
        Producto producto = obtenerProducto(productoId);
        if (!producto.isActivo()) {
            throw new EMarketException("El producto '" + producto.getNombre()
                    + "' ya no esta disponible en el catalogo.");
        }
        Map<String, Integer> items = carritos.computeIfAbsent(clienteId, k -> new LinkedHashMap<>());
        int cantidadActual = items.getOrDefault(productoId, 0);
        int nuevaCantidad  = cantidadActual + cantidad;
        if (!producto.verificarStock(nuevaCantidad)) {
            throw new EMarketException("Stock insuficiente. Disponible: " + producto.getStock()
                    + ", solicitado: " + nuevaCantidad);
        }
        items.put(productoId, nuevaCantidad);
        return construirRespuesta(clienteId, items);
    }

    public CarritoResponse actualizarCantidad(String clienteId, String productoId, int cantidad) {
        Producto producto = obtenerProducto(productoId);
        Map<String, Integer> items = carritos.getOrDefault(clienteId, new LinkedHashMap<>());
        if (!items.containsKey(productoId)) {
            throw new EMarketException("Producto no esta en el carrito.");
        }
        if (!producto.verificarStock(cantidad)) {
            throw new EMarketException("Stock insuficiente. Disponible: " + producto.getStock());
        }
        items.put(productoId, cantidad);
        return construirRespuesta(clienteId, items);
    }

    public CarritoResponse eliminarItem(String clienteId, String productoId) {
        Map<String, Integer> items = carritos.getOrDefault(clienteId, new LinkedHashMap<>());
        items.remove(productoId);
        return construirRespuesta(clienteId, items);
    }

    public CarritoResponse vaciar(String clienteId) {
        carritos.remove(clienteId);
        return construirRespuesta(clienteId, Map.of());
    }

    /** Retorna snapshot de items (productoId -> cantidad) para crear un pedido. */
    public Map<String, Integer> getItemsSnapshot(String clienteId) {
        return new LinkedHashMap<>(carritos.getOrDefault(clienteId, Map.of()));
    }

    public boolean estaVacio(String clienteId) {
        Map<String, Integer> items = carritos.get(clienteId);
        return items == null || items.isEmpty();
    }

    private CarritoResponse construirRespuesta(String clienteId, Map<String, Integer> items) {
        List<CarritoItemResponse> itemsResp = new ArrayList<>();
        double total = 0;

        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            Producto p = productoRepository.findById(entry.getKey()).orElse(null);
            if (p == null) continue;
            double subtotal = p.getPrecio() * entry.getValue();
            total += subtotal;
            itemsResp.add(new CarritoItemResponse(
                    p.getId(), p.getNombre(), p.getPrecio(), entry.getValue(), subtotal));
        }

        CarritoResponse resp = new CarritoResponse();
        resp.setClienteId(clienteId);
        resp.setItems(itemsResp);
        resp.setTotal(total);
        return resp;
    }

    private Producto obtenerProducto(String productoId) {
        return productoRepository.findById(productoId)
                .orElseThrow(() -> new EMarketException("Producto no encontrado: " + productoId));
    }
}
