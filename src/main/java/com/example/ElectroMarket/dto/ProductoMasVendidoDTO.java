package com.example.ElectroMarket.dto;

import lombok.Data;

@Data
public class ProductoMasVendidoDTO {
    private String nombre;
    private Long unidadesVendidas;
    private Double ingresosTotales;
    
    // O si usas diferentes nombres en tu consulta
    private String nombreProducto;
    private Long totalVendido;
    private Double totalIngresos;
}