package com.emarket.repository;

import com.emarket.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, String> {
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    // Catalogo cliente: solo productos activos (baja logica)
    List<Producto> findByActivoTrue();
    List<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(String nombre);
}
