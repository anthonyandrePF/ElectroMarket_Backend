package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.dto.DashboardDTO;
import com.example.ElectroMarket.dto.ProductoBajoStockDTO;
import com.example.ElectroMarket.dto.ProductoMasVendidoDTO;
import com.example.ElectroMarket.dto.VentasPorDiaDTO;
import com.example.ElectroMarket.dto.VentasPorMesDTO;
import com.example.ElectroMarket.repository.DashboardRepository;
import com.example.ElectroMarket.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardRepository dashboardRepository;

    @Override
    public DashboardDTO obtenerResumen() {
        DashboardDTO resumen = new DashboardDTO();
        
        // Obtener datos del repositorio
        Long totalVentas = dashboardRepository.obtenerTotalVentas();
        Double ingresosTotales = dashboardRepository.obtenerIngresosTotales();
        Long totalProductos = dashboardRepository.obtenerTotalProductos();
        Long totalClientes = dashboardRepository.obtenerTotalClientes();
        Long ventasHoy = dashboardRepository.obtenerVentasHoy();
        Double ingresosHoy = dashboardRepository.obtenerIngresosHoy();
        Integer productosBajoStock = dashboardRepository.obtenerProductosBajoStock();

         // Agregar en obtenerResumen()
        Long productosVendidosHoy = dashboardRepository.obtenerProductosVendidosHoy();
        resumen.setUnidadesVendidasHoy(productosVendidosHoy != null ? productosVendidosHoy.intValue() : 0);
        
        // Establecer valores en el DTO
        resumen.setTotalVentas(totalVentas != null ? totalVentas : 0L);
        resumen.setIngresosTotales(ingresosTotales != null ? ingresosTotales : 0.0);
        resumen.setTotalProductos(totalProductos != null ? totalProductos : 0L);
        resumen.setTotalClientes(totalClientes != null ? totalClientes : 0L);
        resumen.setVentasHoy(ventasHoy != null ? ventasHoy : 0L);
        resumen.setIngresosHoy(ingresosHoy != null ? ingresosHoy : 0.0);
        resumen.setProductosBajoStock(productosBajoStock != null ? productosBajoStock : 0);
        
        return resumen;
    }

    @Override
    public List<VentasPorMesDTO> obtenerVentasPorMes() {
        return dashboardRepository.obtenerVentasPorMes();
    }

    @Override
    public List<VentasPorDiaDTO> obtenerVentasPorDia() {
        return dashboardRepository.obtenerVentasPorDia();
    }

    @Override
    public List<ProductoMasVendidoDTO> obtenerProductosMasVendidos() {
        return dashboardRepository.obtenerProductosMasVendidos();
    }

    @Override
    public List<ProductoBajoStockDTO> obtenerProductosBajoStock() {
        return dashboardRepository.obtenerListaProductosBajoStock();
    }
}