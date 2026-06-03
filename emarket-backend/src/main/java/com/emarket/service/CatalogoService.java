package com.emarket.service;

import com.emarket.model.Categoria;
import com.emarket.model.Producto;
import com.emarket.repository.CategoriaRepository;
import com.emarket.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogoService {

    private final ProductoRepository  productoRepository;
    private final CategoriaRepository categoriaRepository;

    public CatalogoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository) {
        this.productoRepository  = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Producto> listarProductos(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return productoRepository.findAll();
        }
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    /**
     * Retorna las categorias raiz. Cada una lleva sus subcategorias (EAGER).
     * PATRON COMPOSITE — la jerarquia completa se construye recursivamente.
     */
    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findByParentIsNull();
    }

    /**
     * Filtra productos de una categoria y sus subcategorias (Composite).
     */
    @Transactional(readOnly = true)
    public List<Producto> productosPorCategoria(String nombreCategoria) {
        return categoriaRepository.findByParentIsNull().stream()
                .map(raiz -> raiz.buscarPorNombre(nombreCategoria))
                .filter(c -> c != null)
                .findFirst()
                .map(Categoria::listarTodosLosProductos)
                .orElse(List.of());
    }

    /**
     * Filtra productos por ID exacto de categoria (evita colisiones de nombre).
     */
    @Transactional(readOnly = true)
    public List<Producto> productosPorCategoriaId(String categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .map(Categoria::listarTodosLosProductos)
                .orElse(List.of());
    }
}
