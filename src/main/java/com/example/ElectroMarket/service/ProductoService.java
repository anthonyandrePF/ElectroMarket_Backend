package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoService {

    List<Producto> listar();
    Optional<Producto> buscarPorId(Long id);

    // Categoría se mantiene igual
    List<Producto> listarPorCategoria(Long categoriaId);

    // Marca ahora es texto
    List<Producto> listarPorMarca(String marca);

    // Proveedor ahora es texto
   List<Producto> listarPorProveedor(Long idProveedor);


    Producto guardar(Producto producto);
    Producto actualizar(Long id, Producto producto);
    void eliminar(Long id);
}
