package com.example.ElectroMarket.repository;

import com.example.ElectroMarket.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    // Buscar ventas por id de cliente (sin JOIN FETCH)
    List<Venta> findByClienteIdCliente(Long idCliente);

    // Buscar ventas por cliente con detalles incluidos
    @Query("SELECT DISTINCT v FROM Venta v " +
            "LEFT JOIN FETCH v.detalles d " +
            "WHERE v.cliente.idCliente = :clienteId " +
            "ORDER BY v.fecha DESC")
    List<Venta> findByClienteWithDetalles(@Param("clienteId") Long clienteId);

    // Buscar una venta específica trayendo también sus detalles
    @Query("SELECT v FROM Venta v LEFT JOIN FETCH v.detalles d LEFT JOIN FETCH d.producto WHERE v.idVenta = :id")
Venta findByIdWithDetalles(@Param("id") Long id);

}
