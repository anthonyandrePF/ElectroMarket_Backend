package com.example.ElectroMarket.repository;

import com.example.ElectroMarket.model.DetalleVenta;
import com.example.ElectroMarket.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    // Métodos existentes
    List<DetalleVenta> findByVenta(Venta venta);
    List<DetalleVenta> findByVenta_IdVenta(Long idVenta);
    void deleteByVenta(Venta venta);

    // 🔹 NUEVO: buscar detalles por id de producto
    List<DetalleVenta> findByProducto_IdProducto(Long idProducto);
    
    // 🔹 NUEVO: eliminar detalles por producto
    void deleteByProducto_IdProducto(Long idProducto);
}

