package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Venta;
import com.example.ElectroMarket.repository.VentaRepository;
import com.example.ElectroMarket.service.VentaService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;

    @Override
    public List<Venta> listar() {
        return ventaRepository.findAll();
    }

    @Override
    public Optional<Venta> buscarPorId(Long id) {
        return ventaRepository.findById(id);
    }

    @Override
    public List<Venta> listarPorCliente(Long clienteId) {
        return ventaRepository.findByClienteIdCliente(clienteId);
    }

    @Override
    public Venta guardar(Venta venta) {
        return ventaRepository.save(venta);
    }

    @Override
    public Venta actualizar(Long id, Venta venta) {
        return ventaRepository.findById(id)
                .map(v -> {
                    v.setFecha(venta.getFecha());
                    v.setCliente(venta.getCliente());
                    v.setUsuario(venta.getUsuario());
                    return ventaRepository.save(v);
                }).orElseThrow(() -> new RuntimeException("Venta no encontrada"));
    }

    @Override
    public void eliminar(Long id) {
        ventaRepository.deleteById(id);
    }
}
