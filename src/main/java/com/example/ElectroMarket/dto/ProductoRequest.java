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
    private Long idProveedor;
    private Long idMarca;
    private List<String> imagenes; // Lista de URLs de imágenes
    private Integer imagenPrincipal; // Índice de la imagen principal
}