package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.model.DetalleVenta;
import com.example.ElectroMarket.service.DetalleVentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/detalle-venta")
@CrossOrigin(origins = "*")
public class DetalleVentaController {

    @Autowired
    private DetalleVentaService detalleVentaService;

    // Obtener detalles por venta
    @GetMapping("/venta/{idVenta}")
    public List<DetalleVenta> obtenerPorVenta(@PathVariable Long idVenta) {
        return detalleVentaService.obtenerDetallesPorVenta(idVenta);
    }

    // Guardar un detalle de venta
    @PostMapping
    public DetalleVenta guardar(@RequestBody DetalleVenta detalle) {
        return detalleVentaService.guardarDetalle(detalle);
    }

    // Eliminar un detalle por ID
    @DeleteMapping("/{idDetalle}")
    public String eliminar(@PathVariable Long idDetalle) {
        try {
            detalleVentaService.eliminarDetalle(idDetalle);
            return "Detalle eliminado correctamente";
        } catch (Exception e) {
            return "Error al eliminar detalle: " + e.getMessage();
        }
    }

    // Eliminar todos los detalles por venta
    @DeleteMapping("/venta/{idVenta}")
    public String eliminarPorVenta(@PathVariable Long idVenta) {
        try {
            detalleVentaService.eliminarDetallesPorVenta(idVenta);
            return "Detalles eliminados correctamente";
        } catch (Exception e) {
            return "Error al eliminar detalles: " + e.getMessage();
        }
    }
}
