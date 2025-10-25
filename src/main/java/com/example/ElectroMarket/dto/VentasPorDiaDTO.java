package com.example.ElectroMarket.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class VentasPorDiaDTO {
    private LocalDate fecha;
    private Long cantidadVentas;        // Coincide con "cantidadVentas" en SQL
    private Double totalVentas;         // Coincide con "totalVentas" en SQL
    private Long totalProductosVendidos; // Coincide con "totalProductosVendidos" en SQL
}