package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.ProductoImagen;
import com.example.ElectroMarket.repository.ProductoImagenRepository;
import com.example.ElectroMarket.service.ProductoImagenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductoImagenServiceImpl implements ProductoImagenService {

    private final ProductoImagenRepository productoImagenRepository;

    @Override
    public List<ProductoImagen> listarPorProducto(Long idProducto) {
        return productoImagenRepository.findByProductoIdProducto(idProducto);
    }

    @Override
    public Optional<ProductoImagen> buscarPorId(Long id) {
        return productoImagenRepository.findById(id);
    }

    @Override
    public Optional<ProductoImagen> buscarImagenPrincipal(Long idProducto) {
        return productoImagenRepository.findImagenPrincipalByProductoId(idProducto);
    }

    @Override
    public ProductoImagen guardar(ProductoImagen productoImagen) {
        return productoImagenRepository.save(productoImagen);
    }

    @Override
    public ProductoImagen actualizar(Long id, ProductoImagen productoImagen) {
        return productoImagenRepository.findById(id)
                .map(imagen -> {
                    imagen.setUrlImagen(productoImagen.getUrlImagen());
                    imagen.setPrincipal(productoImagen.getPrincipal());
                    return productoImagenRepository.save(imagen);
                }).orElseThrow(() -> new RuntimeException("Imagen no encontrada"));
    }

    @Override
    public void eliminarPorProducto(Long idProducto) {
        productoImagenRepository.deleteByProductoId(idProducto);
    }

    @Override
    public void eliminar(Long id) {
        productoImagenRepository.deleteById(id);
    }
}