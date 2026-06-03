package com.emarket.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "usuarios")
@Getter
@Setter
public abstract class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String nombre;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    protected Usuario() {}

    protected Usuario(String nombre, String email, String password) {
        this.nombre   = nombre;
        this.email    = email;
        this.password = password;
    }

    public abstract String getRol();

    @Override
    public String toString() {
        return "[" + getRol() + "] " + nombre + " <" + email + ">";
    }
}
