package com.example.ElectroMarket.service;

import com.example.ElectroMarket.dto.VentaRequest;
import com.example.ElectroMarket.model.Venta;

import java.util.List;
import java.util.Optional;

public interface VentaService {

    // Listar todas las ventas
    List<Venta> listar();

    // Buscar venta por ID (sin JOIN FETCH)
    Optional<Venta> buscarPorId(Long id);

    // Buscar venta por ID con detalles
    Optional<Venta> buscarPorIdConDetalles(Long id);

    // Listar ventas por id de cliente (sin detalles)
    List<Venta> listarPorCliente(Long clienteId);

    // Listar ventas por cliente con detalles
    List<Venta> listarPorClienteConDetalles(Long clienteId);

    // Guardar venta (usado internamente)
    Venta guardar(Venta venta);

    // Actualizar venta
    Venta actualizar(Long id, Venta venta);

    // Registrar una venta completa desde el request
    Venta registrarVenta(VentaRequest request);

    // Eliminar venta
    void eliminar(Long id);
}
