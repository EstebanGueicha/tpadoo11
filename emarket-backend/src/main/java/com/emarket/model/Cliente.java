package com.emarket.model;

import com.emarket.patron.observer.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Cliente del sistema.
 * Mantiene la lista de tipos de notificacion para reconstruir los Observers al crear pedidos.
 */
@Entity
@Table(name = "clientes")
@Getter
@Setter
public class Cliente extends Usuario {

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Pedido> pedidos = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "cliente_notificaciones",
                     joinColumns = @JoinColumn(name = "cliente_id"))
    @Column(name = "tipo_notificacion")
    private List<String> tiposNotificacion = new ArrayList<>();

    public Cliente() {}

    public Cliente(String nombre, String email, String password) {
        super(nombre, email, password);
        this.tiposNotificacion = new ArrayList<>(List.of("EMAIL"));
    }

    @Override
    public String getRol() {
        return "CLIENTE";
    }

    /**
     * Reconstruye la lista de Observers a partir de los tipos almacenados.
     * Integra el PATRON OBSERVER con la persistencia: los tipos se guardan como String
     * y se instancian como objetos concretos al crear un pedido.
     */
    public List<Observer> construirObservers() {
        List<Observer> observers = new ArrayList<>();
        for (String tipo : tiposNotificacion) {
            Observer o = switch (tipo.toUpperCase()) {
                case "EMAIL" -> new EmailNotificacion(getEmail());
                case "SMS"   -> new SMSNotificacion("+5491112345678");
                case "PUSH"  -> new PushNotificacion("device-token-" + getId());
                default      -> null;
            };
            if (o != null) observers.add(o);
        }
        return observers;
    }
}
