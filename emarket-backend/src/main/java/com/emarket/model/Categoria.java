package com.emarket.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Categoria de productos con soporte para subcategorias anidadas.
 * PATRON COMPOSITE — Composite con persistencia JPA.
 */
@Entity
@Table(name = "categorias")
@Getter
@Setter
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Categoria parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Categoria> subcategorias = new ArrayList<>();

    @OneToMany(mappedBy = "categoria", fetch = FetchType.EAGER)
    private List<Producto> productos = new ArrayList<>();

    public Categoria() {}

    public Categoria(String nombre) {
        this.nombre = nombre;
    }

    /** PATRON COMPOSITE — lista recursiva de productos de toda la rama. */
    public List<Producto> listarTodosLosProductos() {
        List<Producto> todos = new ArrayList<>(productos);
        for (Categoria sub : subcategorias) {
            todos.addAll(sub.listarTodosLosProductos());
        }
        return todos;
    }

    public Categoria buscarPorNombre(String nombre) {
        if (this.nombre.equalsIgnoreCase(nombre)) return this;
        for (Categoria sub : subcategorias) {
            Categoria encontrada = sub.buscarPorNombre(nombre);
            if (encontrada != null) return encontrada;
        }
        return null;
    }
}
