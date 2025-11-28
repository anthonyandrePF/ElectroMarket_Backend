package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.ProductoImagen;
import java.util.List;
import java.util.Optional;

public interface ProductoImagenService {

    List<ProductoImagen> listarPorProducto(Long idProducto);

    Optional<ProductoImagen> buscarPorId(Long id);

    Optional<ProductoImagen> buscarImagenPrincipal(Long idProducto);

    ProductoImagen guardar(ProductoImagen productoImagen);

    ProductoImagen actualizar(Long id, ProductoImagen productoImagen);

    void eliminarPorProducto(Long idProducto);

    void eliminar(Long id);

    // 🔥 Agregar imagen a un producto específico
    ProductoImagen agregarAProducto(Long productoId, ProductoImagen imagen);

    // 🔥 Establecer una imagen como imagen principal del producto
    void establecerPrincipal(Long imagenId);

    // 🔥 Quitar la imagen principal de un producto (todas quedan principal=false)
    void quitarPrincipal(Long productoId);
}
