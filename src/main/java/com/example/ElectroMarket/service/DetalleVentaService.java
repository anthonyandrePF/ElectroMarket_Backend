package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.DetalleVenta;

import java.util.List;

public interface DetalleVentaService {

    List<DetalleVenta> obtenerDetallesPorVenta(Long idVenta);

    DetalleVenta guardarDetalle(DetalleVenta detalle);

    void eliminarDetalle(Long idDetalle);

    void eliminarDetallesPorVenta(Long idVenta);

    // 🔹 NUEVO
    void eliminarPorProducto(Long idProducto);
}
