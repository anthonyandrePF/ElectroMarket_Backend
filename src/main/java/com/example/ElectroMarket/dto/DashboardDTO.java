package com.example.ElectroMarket.dto;

import lombok.Data;

@Data
public class DashboardDTO {
    private Long ventasHoy;           // Número de ventas hoy
    private Double ingresosHoy;       // Ingresos de hoy
    private Integer productosBajoStock; // Productos con stock bajo
    private Long totalVentas;         // Total de ventas general
    private Double ingresosTotales;   // Ingresos totales
    private Long totalProductos;   // Total de productos
    private Long totalClientes;       // Total de clientes
    
    // Si necesitas más propiedades para el frontend
    private Integer unidadesVendidasHoy; // Unidades vendidas hoy
    private Double ingresosMes;       // Ingresos del mes
    private Long ventasMes;           // Ventas del mes
}