package com.emarket.repository;

import com.emarket.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, String> {
    List<Categoria> findByParentIsNull();
    Optional<Categoria> findByNombreIgnoreCase(String nombre);
}
