package com.emarket.model;

import com.emarket.patron.observer.Observer;
import com.emarket.patron.state.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido del cliente.
 *
 * PATRON STATE — Contexto. El estado actual (EstadoPedido) se persiste como
 * enum EstadoNombre y se reconstruye como objeto concreto en @PostLoad.
 *
 * PATRON OBSERVER — Sujeto Observable. Los observers se reconstruyen desde el
 * Cliente al crear/cargar el pedido y se notifican en cada cambio de estado.
 */
@Entity
@Table(name = "pedidos")
@Getter
@Setter
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nombre", nullable = false)
    private EstadoNombre estadoNombre;

    @Transient
    private EstadoPedido estado;

    @Transient
    private List<Observer> observers = new ArrayList<>();

    private String metodoPagoUsado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "pedido_id")
    private List<ItemCarrito> items = new ArrayList<>();

    public Pedido() {}

    @PrePersist
    public void prePersist() {
        if (fecha == null)         fecha        = LocalDateTime.now();
        if (estadoNombre == null)  estadoNombre = EstadoNombre.PENDIENTE;
        if (observers == null)     observers    = new ArrayList<>();
        if (estado == null)        estado       = new EstadoPendiente();
    }

    /** Reconstruye el objeto EstadoPedido desde el String persistido. PATRON STATE. */
    @PostLoad
    public void reconstruirEstado() {
        if (observers == null) observers = new ArrayList<>();
        this.estado = switch (estadoNombre) {
            case PENDIENTE  -> new EstadoPendiente();
            case PAGADO     -> new EstadoPagado();
            case ENVIADO    -> new EstadoEnviado();
            case ENTREGADO  -> new EstadoEntregado();
        };
    }

    /**
     * Avanza al siguiente estado. PATRON STATE — delega en el estado actual.
     * El estado concreto llama cambiarEstado() que dispara notificaciones. PATRON OBSERVER.
     */
    public void avanzarEstado() {
        if (estado == null) reconstruirEstado();
        estado.avanzar(this);
        this.estadoNombre = EstadoNombre.valueOf(estado.getNombre());
    }

    /**
     * Transicion de estado invocada por los EstadoXxx concretos. PATRON STATE + OBSERVER.
     */
    public void cambiarEstado(EstadoPedido nuevoEstado) {
        this.estado      = nuevoEstado;
        this.estadoNombre = EstadoNombre.valueOf(nuevoEstado.getNombre());
        notificar();
    }

    public void agregarObserver(Observer o) {
        if (observers == null) observers = new ArrayList<>();
        observers.add(o);
    }

    /** Broadcast a todos los observers registrados. PATRON OBSERVER. */
    public void notificar() {
        if (observers != null) {
            observers.forEach(o -> o.actualizar(this));
        }
    }

    public String getNombreEstado() {
        return estadoNombre != null ? estadoNombre.name() : "PENDIENTE";
    }

    public double getTotal() {
        return items.stream().mapToDouble(ItemCarrito::subtotal).sum();
    }
}
