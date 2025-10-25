package com.example.ElectroMarket.dto;

import lombok.Data;

@Data
public class VentasPorMesDTO {
    private Integer mes;
    private Integer anio;
    private Long cantidadVentas;  // Debe coincidir con "cantidadVentas" en SQL
    private Double totalVentas;   // Debe coincidir con "totalVentas" en SQL
}