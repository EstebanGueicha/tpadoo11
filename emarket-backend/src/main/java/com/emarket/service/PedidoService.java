package com.emarket.service;

import com.emarket.exception.EMarketException;
import com.emarket.model.*;
import com.emarket.patron.observer.Observer;
import com.emarket.patron.strategy.*;
import com.emarket.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Gestiona el ciclo de vida de los pedidos.
 *
 * GRASP Creador: crea Pedidos y gestiona su ciclo.
 * DIP: depende de MetodoPago (interface Strategy), no de implementaciones concretas.
 */
@Service
public class PedidoService {

    private final PedidoRepository    pedidoRepository;
    private final ProductoRepository  productoRepository;
    private final UsuarioRepository   usuarioRepository;
    private final CarritoService      carritoService;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository,
                         CarritoService carritoService) {
        this.pedidoRepository   = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository  = usuarioRepository;
        this.carritoService     = carritoService;
    }

    /**
     * Confirma la compra del carrito del cliente.
     * Flujo: validar carrito → Strategy (procesar pago) → descontar stock →
     *        crear Pedido → registrar Observers (del Cliente) → vaciar carrito.
     */
    @Transactional
    public Pedido confirmarCompra(String clienteId, String metodoPagoNombre) {
        if (carritoService.estaVacio(clienteId)) {
            throw new EMarketException("Carrito vacio. Agrega productos antes de confirmar.");
        }

        Cliente cliente = (Cliente) usuarioRepository.findById(clienteId)
                .orElseThrow(() -> new EMarketException("Cliente no encontrado: " + clienteId));

        Map<String, Integer> itemsSnapshot = carritoService.getItemsSnapshot(clienteId);

        // Calcular total para Strategy
        double total = itemsSnapshot.entrySet().stream()
                .mapToDouble(e -> {
                    Producto p = productoRepository.findById(e.getKey())
                            .orElseThrow(() -> new EMarketException("Producto no encontrado: " + e.getKey()));
                    return p.getPrecio() * e.getValue();
                })
                .sum();

        // PATRON STRATEGY — procesar pago
        MetodoPago metodoPago = crearMetodoPago(metodoPagoNombre);
        if (!metodoPago.procesarPago(total)) {
            throw new EMarketException("Pago rechazado. Intente con otro metodo.");
        }

        // Descontar stock y crear items del pedido
        List<ItemCarrito> itemsPedido = itemsSnapshot.entrySet().stream()
                .map(e -> {
                    Producto p = productoRepository.findById(e.getKey())
                            .orElseThrow(() -> new EMarketException("Producto no encontrado: " + e.getKey()));
                    p.descontarStock(e.getValue());
                    productoRepository.save(p);
                    return new ItemCarrito(p, e.getValue());
                })
                .collect(Collectors.toList());

        // Crear y persistir pedido
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setMetodoPagoUsado(metodoPago.getNombre());
        pedido.setEstadoNombre(EstadoNombre.PENDIENTE);
        pedido.getItems().addAll(itemsPedido);
        Pedido guardado = pedidoRepository.save(pedido);

        // PATRON OBSERVER — registrar observers del cliente y notificar creacion
        List<Observer> observers = cliente.construirObservers();
        observers.forEach(guardado::agregarObserver);
        System.out.println("[PEDIDO] Pedido #" + guardado.getId().substring(0, 8).toUpperCase()
                + " registrado. Total: $" + String.format("%,.0f", total));

        // Vaciar carrito
        carritoService.vaciar(clienteId);

        return guardado;
    }

    /**
     * Avanza el estado del pedido. Solo para administradores.
     * PATRON STATE — delega en el estado actual del pedido.
     * PATRON OBSERVER — los observers del cliente son notificados.
     */
    @Transactional
    public Pedido avanzarEstado(String pedidoId, String adminId) {
        // Validar admin
        usuarioRepository.findById(adminId)
                .filter(u -> u.getRol().equals("ADMINISTRADOR"))
                .orElseThrow(() -> new EMarketException(
                        "Solo un administrador puede avanzar el estado de un pedido."));

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new EMarketException("Pedido no encontrado: " + pedidoId));

        // Re-registrar observers del cliente para esta sesion
        if (pedido.getCliente() != null) {
            pedido.getCliente().construirObservers().forEach(pedido::agregarObserver);
        }

        pedido.avanzarEstado(); // State pattern + Observer notification
        return pedidoRepository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorCliente(String clienteId) {
        return pedidoRepository.findByClienteId(clienteId);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    private MetodoPago crearMetodoPago(String nombre) {
        return switch (nombre.toUpperCase()) {
            case "TARJETA"       -> new TarjetaCredito();
            case "PAYPAL"        -> new PayPal();
            case "TRANSFERENCIA" -> new Transferencia();
            default -> throw new EMarketException(
                    "Metodo de pago invalido: " + nombre + ". Use TARJETA, PAYPAL o TRANSFERENCIA.");
        };
    }
}
