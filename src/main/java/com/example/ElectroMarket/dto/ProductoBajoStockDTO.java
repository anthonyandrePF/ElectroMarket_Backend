package com.example.ElectroMarket.dto;

import lombok.Data;

@Data
public class ProductoBajoStockDTO {
    private Long idProducto;
    private String nombre;
    private Integer stock;
    private String categoria;
    private String marca;
    private Double precio;
}

