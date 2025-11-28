package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Producto;
import com.example.ElectroMarket.repository.ProductoRepository;
import com.example.ElectroMarket.service.ProductoService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;

    @Override
    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    @Override
    public Optional<Producto> buscarPorId(Long id) {
        return productoRepository.findById(id);
    }

    @Override
    public List<Producto> listarPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoria_IdCategoria(categoriaId);
    }

    @Override
    public List<Producto> listarPorMarca(String nombreMarca) {
        return productoRepository.findByMarca_Nombre(nombreMarca);
    }

   public List<Producto> listarPorProveedor(Long idProveedor) {
    return productoRepository.findByProveedor_IdProveedor(idProveedor);
}

    @Override
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    @Override
    public Producto actualizar(Long id, Producto producto) {
        return productoRepository.findById(id).map(p -> {

            p.setNombre(producto.getNombre());
            p.setDescripcion(producto.getDescripcion());
            p.setPrecio(producto.getPrecio());
            p.setStock(producto.getStock());
            p.setCategoria(producto.getCategoria());
            p.setProveedor(producto.getProveedor());
            p.setMarca(producto.getMarca());

            return productoRepository.save(p);

        }).orElseThrow(() -> new RuntimeException("Producto no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        productoRepository.deleteById(id);
    }
}
