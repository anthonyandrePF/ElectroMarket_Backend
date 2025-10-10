package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoService {
    List<Producto> listar();
    Optional<Producto> buscarPorId(Long id);
    List<Producto> listarPorCategoria(Long categoriaId);
    List<Producto> listarPorMarca(Long marcaId);
    Producto guardar(Producto producto);
    Producto actualizar(Long id, Producto producto);
    void eliminar(Long id);
}
