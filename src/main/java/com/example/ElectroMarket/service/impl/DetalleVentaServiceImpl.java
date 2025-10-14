package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.DetalleVenta;
import com.example.ElectroMarket.repository.DetalleVentaRepository;
import com.example.ElectroMarket.service.DetalleVentaService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DetalleVentaServiceImpl implements DetalleVentaService {

    private final DetalleVentaRepository detalleVentaRepository;

    @Override
    public List<DetalleVenta> listarPorVenta(Long ventaId) {
        return detalleVentaRepository.findByVentaIdVenta(ventaId);
    }

    @Override
    public Optional<DetalleVenta> buscarPorId(Long id) {
        return detalleVentaRepository.findById(id);
    }

    @Override
    public DetalleVenta guardar(DetalleVenta detalle) {
        return detalleVentaRepository.save(detalle);
    }

    @Override
    public void eliminar(Long id) {
        detalleVentaRepository.deleteById(id);
    }

    @Override
    public DetalleVenta actualizar(Long id, DetalleVenta detalle) {
        Optional<DetalleVenta> existente = detalleVentaRepository.findById(id);
        if (existente.isPresent()) {
            DetalleVenta actualizado = existente.get();
            // Actualiza los campos necesarios aquí, por ejemplo:
            actualizado.setCantidad(detalle.getCantidad());
            actualizado.setPrecioUnitario(detalle.getPrecioUnitario());
            actualizado.setProducto(detalle.getProducto());
            actualizado.setVenta(detalle.getVenta());
            // Agrega otros campos según sea necesario
            return detalleVentaRepository.save(actualizado);
        } else {
            throw new RuntimeException("DetalleVenta no encontrado con id: " + id);
        }
    }
}
