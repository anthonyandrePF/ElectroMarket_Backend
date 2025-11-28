package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.dto.VentaRequest;
import com.example.ElectroMarket.model.Cliente;
import com.example.ElectroMarket.model.DetalleVenta;
import com.example.ElectroMarket.model.Producto;
import com.example.ElectroMarket.model.Venta;
import com.example.ElectroMarket.repository.ClienteRepository;
import com.example.ElectroMarket.repository.ProductoRepository;
import com.example.ElectroMarket.repository.VentaRepository;
import com.example.ElectroMarket.service.VentaService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;

    // ---------------------------
    // LISTAR
    // ---------------------------
    @Override
    public List<Venta> listar() {
        return ventaRepository.findAll();
    }

    // Buscar por ID (normal, sin detalles)
    @Override
    public Optional<Venta> buscarPorId(Long id) {
        return ventaRepository.findById(id);
    }

    @Override
public Optional<Venta> buscarPorIdConDetalles(Long id) {
    Venta venta = ventaRepository.findByIdWithDetalles(id);
    return Optional.ofNullable(venta);
}


    // Listas por cliente
    @Override
    public List<Venta> listarPorCliente(Long clienteId) {
        return ventaRepository.findByClienteIdCliente(clienteId);
    }

    @Override
    public List<Venta> listarPorClienteConDetalles(Long clienteId) {
        return ventaRepository.findByClienteWithDetalles(clienteId);
    }

    // ---------------------------
    // GUARDAR Y ACTUALIZAR
    // ---------------------------
    @Override
    @Transactional
    public Venta guardar(Venta venta) {
        return ventaRepository.save(venta);
    }

    @Override
    @Transactional
    public Venta actualizar(Long id, Venta venta) {
        return ventaRepository.findById(id)
                .map(v -> {
                    // Actualizar solo los campos provistos en el body (parcial)
                    if (venta.getCliente() != null) {
                        v.setCliente(venta.getCliente());
                    }

                    if (venta.getFecha() != null) {
                        v.setFecha(venta.getFecha());
                    }

                    // Actualizar estado si viene en el body
                    if (venta.getEstado() != null) {
                        v.setEstado(venta.getEstado());
                    }

                    if (venta.getDetalles() != null) {
                        v.setDetalles(venta.getDetalles());
                    }

                    return ventaRepository.save(v);
                })
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
    }

    // ---------------------------
    // ELIMINAR
    // ---------------------------
    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!ventaRepository.existsById(id)) {
            throw new RuntimeException("Venta no encontrada");
        }
        ventaRepository.deleteById(id);
    }

    // ---------------------------
    // REGISTRAR VENTA COMPLETA
    // ---------------------------
    @Override
    @Transactional
    public Venta registrarVenta(VentaRequest request) {

        Cliente cliente = clienteRepository.findById(request.getIdCliente())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        Venta venta = new Venta();
        venta.setCliente(cliente);
        venta.setFecha(LocalDateTime.now());
        venta.setEstado("Pendiente");
        venta.setDetalles(new ArrayList<>());

        BigDecimal totalVenta = BigDecimal.ZERO;

        for (VentaRequest.DetalleVentaRequest item : request.getDetalles()) {

            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            if (producto.getStock() < item.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getNombre());
            }

            // Actualizar el stock del producto
            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            // Cálculo subtotal
            BigDecimal precio = producto.getPrecio();
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(item.getCantidad()));

            // Crear detalle
            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setPrecioUnitario(precio);
            detalle.setCantidad(item.getCantidad());

            if (producto.getImagenes() != null && !producto.getImagenes().isEmpty()) {
                
            }

            // Vincular ambos lados
            venta.getDetalles().add(detalle);

            totalVenta = totalVenta.add(subtotal);
        }

        // Guardar venta y detalles
        return ventaRepository.save(venta);
    }
}
