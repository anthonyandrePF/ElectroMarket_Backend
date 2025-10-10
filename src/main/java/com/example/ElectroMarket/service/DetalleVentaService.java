package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.DetalleVenta;
import java.util.List;
import java.util.Optional;

public interface DetalleVentaService {
    List<DetalleVenta> listarPorVenta(Long ventaId);
    Optional<DetalleVenta> buscarPorId(Long id);
    DetalleVenta guardar(DetalleVenta detalle);
    DetalleVenta actualizar(Long id, DetalleVenta detalle);
    void eliminar(Long id);
}
