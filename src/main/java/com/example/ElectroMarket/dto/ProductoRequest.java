package com.example.ElectroMarket.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductoRequest {

    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;

    private Long idCategoria;

    // Proveedor por ID (correcto)
    private Long idProveedor;

    private long marca;

    private List<String> imagenes; 
    private Integer imagenPrincipal; 
}
