package com.example.ElectroMarket.repository;

import com.example.ElectroMarket.dto.ProductoBajoStockDTO;
import com.example.ElectroMarket.dto.ProductoMasVendidoDTO;
import com.example.ElectroMarket.dto.VentasPorDiaDTO;
import com.example.ElectroMarket.dto.VentasPorMesDTO;

import java.util.List;

public interface DashboardRepository {
    Long obtenerTotalVentas();
    Double obtenerIngresosTotales();
    Long obtenerTotalProductos();
    Long obtenerTotalClientes();
    Long obtenerVentasHoy();
    Long obtenerProductosVendidosHoy();
    Double obtenerIngresosHoy();
    Integer obtenerProductosBajoStock();
    List<VentasPorMesDTO> obtenerVentasPorMes();
    List<VentasPorDiaDTO> obtenerVentasPorDia();
    List<ProductoMasVendidoDTO> obtenerProductosMasVendidos();
    List<ProductoBajoStockDTO> obtenerListaProductosBajoStock();
}