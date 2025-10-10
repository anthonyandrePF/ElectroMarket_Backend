package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.ProductoImagen;
import java.util.List;
import java.util.Optional;

public interface ProductoImagenService {
    List<ProductoImagen> listarPorProducto(Long productoId);
    Optional<ProductoImagen> buscarPorId(Long id);
    ProductoImagen guardar(ProductoImagen imagen);
    ProductoImagen actualizar(Long id, ProductoImagen imagen);
    void eliminar(Long id);
}
