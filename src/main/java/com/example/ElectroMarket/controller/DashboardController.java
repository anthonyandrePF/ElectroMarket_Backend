package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.dto.DashboardDTO;
import com.example.ElectroMarket.dto.ProductoBajoStockDTO;
import com.example.ElectroMarket.dto.ProductoMasVendidoDTO;
import com.example.ElectroMarket.dto.VentasPorDiaDTO;
import com.example.ElectroMarket.dto.VentasPorMesDTO;
import com.example.ElectroMarket.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/resumen")
    public ResponseEntity<DashboardDTO> getResumen() {
        try {
            DashboardDTO resumen = dashboardService.obtenerResumen();
            return ResponseEntity.ok(resumen);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/ventas-por-mes")
    public ResponseEntity<List<VentasPorMesDTO>> getVentasPorMes() {
        try {
            List<VentasPorMesDTO> ventas = dashboardService.obtenerVentasPorMes();
            return ResponseEntity.ok(ventas);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/ventas-por-dia")
    public ResponseEntity<List<VentasPorDiaDTO>> getVentasPorDia() {
        try {
            List<VentasPorDiaDTO> ventas = dashboardService.obtenerVentasPorDia();
            return ResponseEntity.ok(ventas);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/productos-mas-vendidos")
    public ResponseEntity<List<ProductoMasVendidoDTO>> getProductosMasVendidos() {
        try {
            List<ProductoMasVendidoDTO> productos = dashboardService.obtenerProductosMasVendidos();
            return ResponseEntity.ok(productos);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/productos-bajo-stock")
    public ResponseEntity<List<ProductoBajoStockDTO>> getProductosBajoStock() {
        try {
            List<ProductoBajoStockDTO> productos = dashboardService.obtenerProductosBajoStock();
            return ResponseEntity.ok(productos);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}