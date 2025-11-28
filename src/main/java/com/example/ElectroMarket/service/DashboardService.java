package com.example.ElectroMarket.service;

import com.example.ElectroMarket.dto.DashboardDTO;
import com.example.ElectroMarket.dto.ProductoBajoStockDTO;
import com.example.ElectroMarket.dto.ProductoMasVendidoDTO;
import com.example.ElectroMarket.dto.VentasPorDiaDTO;
import com.example.ElectroMarket.dto.VentasPorMesDTO;

import java.util.List;

public interface DashboardService {
    DashboardDTO obtenerResumen();
    List<VentasPorMesDTO> obtenerVentasPorMes();
    List<VentasPorDiaDTO> obtenerVentasPorDia();
    List<ProductoMasVendidoDTO> obtenerProductosMasVendidos();
    List<ProductoBajoStockDTO> obtenerProductosBajoStock();
}