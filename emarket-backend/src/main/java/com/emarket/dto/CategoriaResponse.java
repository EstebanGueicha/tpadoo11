package com.emarket.dto;

import com.emarket.model.Categoria;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@Data
public class CategoriaResponse {
    private String id;
    private String nombre;
    private List<CategoriaResponse> subcategorias;
    private int productosCount;

    public static CategoriaResponse from(Categoria c) {
        CategoriaResponse r = new CategoriaResponse();
        r.id             = c.getId();
        r.nombre         = c.getNombre();
        r.productosCount = c.getProductos().size();
        r.subcategorias  = c.getSubcategorias().stream()
                            .map(CategoriaResponse::from)
                            .collect(Collectors.toList());
        return r;
    }
}
