package com.example.ElectroMarket.repository.impl;

import com.example.ElectroMarket.dto.ProductoBajoStockDTO;
import com.example.ElectroMarket.dto.ProductoMasVendidoDTO;
import com.example.ElectroMarket.dto.VentasPorDiaDTO;
import com.example.ElectroMarket.dto.VentasPorMesDTO;
import com.example.ElectroMarket.repository.DashboardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class DashboardRepositoryImpl implements DashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Long obtenerTotalVentas() {
        String sql = "SELECT COUNT(*) FROM venta";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    @Override
    public Double obtenerIngresosTotales() {
        String sql = "SELECT NVL(SUM(dv.cantidad * dv.precio_unitario), 0) FROM detalle_venta dv";
        return jdbcTemplate.queryForObject(sql, Double.class);
    }

    @Override
    public Long obtenerTotalProductos() {
        String sql = "SELECT COUNT(*) FROM producto";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    @Override
    public Long obtenerTotalClientes() {
        String sql = "SELECT COUNT(*) FROM cliente";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    @Override
    public Long obtenerVentasHoy() {
        String sql = "SELECT COUNT(*) FROM venta WHERE TRUNC(fecha) = TRUNC(SYSDATE)";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    @Override
    public Double obtenerIngresosHoy() {
        String sql = "SELECT NVL(SUM(dv.cantidad * dv.precio_unitario), 0) " +
                    "FROM venta v " +
                    "JOIN detalle_venta dv ON v.id_venta = dv.id_venta " +
                    "WHERE TRUNC(v.fecha) = TRUNC(SYSDATE)";
        return jdbcTemplate.queryForObject(sql, Double.class);
    }

    @Override
    public Integer obtenerProductosBajoStock() {
        String sql = "SELECT COUNT(*) FROM producto WHERE stock < 10"; // Productos con menos de 10 unidades
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public List<VentasPorMesDTO> obtenerVentasPorMes() {
        String sql = "SELECT EXTRACT(MONTH FROM fecha) as mes, " +
                    "EXTRACT(YEAR FROM fecha) as anio, " +
                    "COUNT(*) as cantidadVentas, " +
                    "SUM((SELECT SUM(dv2.cantidad * dv2.precio_unitario) " +
                    "     FROM detalle_venta dv2 WHERE dv2.id_venta = v.id_venta)) as totalVentas " +
                    "FROM venta v " +
                    "GROUP BY EXTRACT(MONTH FROM fecha), EXTRACT(YEAR FROM fecha) " +
                    "ORDER BY anio, mes";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(VentasPorMesDTO.class));
    }

    @Override
    public List<VentasPorDiaDTO> obtenerVentasPorDia() {
        String sql = "SELECT TRUNC(fecha) as fecha, " +
                    "COUNT(*) as cantidadVentas, " +
                    "SUM((SELECT SUM(dv2.cantidad * dv2.precio_unitario) " +
                    "     FROM detalle_venta dv2 WHERE dv2.id_venta = v.id_venta)) as totalVentas, " +
                    "SUM((SELECT SUM(dv2.cantidad) " +
                    "     FROM detalle_venta dv2 WHERE dv2.id_venta = v.id_venta)) as totalProductosVendidos " +
                    "FROM venta v " +
                    "WHERE fecha >= TRUNC(SYSDATE) - 30 " +
                    "GROUP BY TRUNC(fecha) " +
                    "ORDER BY fecha DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(VentasPorDiaDTO.class));
    }

    @Override
    public List<ProductoMasVendidoDTO> obtenerProductosMasVendidos() {
        String sql = "SELECT p.nombre as nombre, " +
                    "SUM(dv.cantidad) as unidadesVendidas, " +
                    "SUM(dv.cantidad * dv.precio_unitario) as ingresosTotales " +
                    "FROM detalle_venta dv " +
                    "JOIN producto p ON dv.id_producto = p.id_producto " +
                    "GROUP BY p.id_producto, p.nombre " +
                    "ORDER BY unidadesVendidas DESC " +
                    "FETCH FIRST 10 ROWS ONLY";
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ProductoMasVendidoDTO dto = new ProductoMasVendidoDTO();
            dto.setNombre(rs.getString("nombre"));
            dto.setUnidadesVendidas(rs.getLong("unidadesVendidas"));
            dto.setIngresosTotales(rs.getDouble("ingresosTotales"));
            return dto;
        });
    }

    @Override
    public Long obtenerProductosVendidosHoy() {
        String sql = "SELECT NVL(SUM(dv.cantidad), 0) " +
                    "FROM venta v " +
                    "JOIN detalle_venta dv ON v.id_venta = dv.id_venta " +
                    "WHERE TRUNC(v.fecha) = TRUNC(SYSDATE)";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }

    @Override
    public List<ProductoBajoStockDTO> obtenerListaProductosBajoStock() {
        String sql = "SELECT p.id_producto as idProducto, " +
                    "p.nombre as nombre, " +
                    "p.stock as stock, " +
                    "c.nombre as categoria, " +
                    "m.nombre as marca, " +
                    "p.precio as precio " +
                    "FROM producto p " +
                    "LEFT JOIN categoria c ON p.id_categoria = c.id_categoria " +
                    "LEFT JOIN marca m ON p.id_marca = m.id_marca " +
                    "WHERE p.stock < 10 " +
                    "ORDER BY p.stock ASC";
        
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ProductoBajoStockDTO dto = new ProductoBajoStockDTO();
            dto.setIdProducto(rs.getLong("idProducto"));
            dto.setNombre(rs.getString("nombre"));
            dto.setStock(rs.getInt("stock"));
            dto.setCategoria(rs.getString("categoria"));
            dto.setMarca(rs.getString("marca"));
            dto.setPrecio(rs.getDouble("precio"));
            return dto;
        });
    }

}