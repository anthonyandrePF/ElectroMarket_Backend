package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.ProductoImagen;
import java.util.List;
import java.util.Optional;

public interface ProductoImagenService {
    List<ProductoImagen> listarPorProducto(Long idProducto);
    Optional<ProductoImagen> buscarPorId(Long id); // ✅ AGREGAR ESTE MÉTODO
    Optional<ProductoImagen> buscarImagenPrincipal(Long idProducto);
    ProductoImagen guardar(ProductoImagen productoImagen);
    ProductoImagen actualizar(Long id, ProductoImagen productoImagen); // ✅ AGREGAR ESTE MÉTODO
    void eliminarPorProducto(Long idProducto);
    void eliminar(Long id);
}