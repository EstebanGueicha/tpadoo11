package com.emarket.dto;

import lombok.Data;

import java.util.List;

@Data
public class CarritoResponse {
    private String clienteId;
    private List<CarritoItemResponse> items;
    private double total;
}
