package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.ProductoImagen;
import com.example.ElectroMarket.repository.ProductoImagenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoImagenServiceImpl implements ProductoImagenService {

    private final ProductoImagenRepository productoImagenRepository;

    @Override
    public List<ProductoImagen> listarPorProducto(Long productoId) {
        return productoImagenRepository.findByProductoIdProducto(productoId);
    }

    @Override
    public Optional<ProductoImagen> buscarPorId(Long id) {
        return productoImagenRepository.findById(id);
    }

    @Override
    public ProductoImagen guardar(ProductoImagen imagen) {
        return productoImagenRepository.save(imagen);
    }

    @Override
    public void eliminar(Long id) {
        productoImagenRepository.deleteById(id);
    }

    @Override
    public ProductoImagen actualizar(Long id, ProductoImagen imagen) {
        Optional<ProductoImagen> existente = productoImagenRepository.findById(id);
        if (existente.isPresent()) {
            ProductoImagen actual = existente.get();
            // El modelo define el campo como "urlImagen"
            actual.setUrlImagen(imagen.getUrlImagen());
            actual.setProducto(imagen.getProducto());
            // Agrega aquí cualquier otro campo que deba actualizarse
            return productoImagenRepository.save(actual);
        } else {
            throw new IllegalArgumentException("Imagen con id " + id + " no encontrada.");
        }
    }
}
