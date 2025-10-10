package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.Venta;
import java.util.List;
import java.util.Optional;

public interface VentaService {
    List<Venta> listar();
    Optional<Venta> buscarPorId(Long id);
    List<Venta> listarPorCliente(Long clienteId);
    Venta guardar(Venta venta);
    Venta actualizar(Long id, Venta venta);
    void eliminar(Long id);
}
