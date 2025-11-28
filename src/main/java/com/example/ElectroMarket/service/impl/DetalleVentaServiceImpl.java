package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.DetalleVenta;
import com.example.ElectroMarket.model.Venta;
import com.example.ElectroMarket.repository.DetalleVentaRepository;
import com.example.ElectroMarket.repository.VentaRepository;
import com.example.ElectroMarket.service.DetalleVentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DetalleVentaServiceImpl implements DetalleVentaService {

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Override
    public List<DetalleVenta> obtenerDetallesPorVenta(Long idVenta) {
        return detalleVentaRepository.findByVenta_IdVenta(idVenta);
    }

    @Override
    public DetalleVenta guardarDetalle(DetalleVenta detalle) {
        return detalleVentaRepository.save(detalle);
    }

    @Override
    public void eliminarDetalle(Long idDetalle) {
        detalleVentaRepository.deleteById(idDetalle);
    }

    @Override
    public void eliminarDetallesPorVenta(Long idVenta) {
        Optional<Venta> ventaOpt = ventaRepository.findById(idVenta);
        ventaOpt.ifPresent(detalleVentaRepository::deleteByVenta);
    }

    // 🔹 NUEVO: Eliminar todos los detalles de ventas asociados a un producto
    @Override
    @Transactional
    public void eliminarPorProducto(Long idProducto) {
        detalleVentaRepository.deleteByProducto_IdProducto(idProducto);
    }
}
