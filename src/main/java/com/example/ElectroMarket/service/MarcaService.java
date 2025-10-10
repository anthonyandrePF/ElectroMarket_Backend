package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.Marca;
import java.util.List;
import java.util.Optional;

public interface MarcaService {
    List<Marca> listar();
    Optional<Marca> buscarPorId(Long id);
    Marca guardar(Marca marca);
    Marca actualizar(Long id, Marca marca);
    void eliminar(Long id);
}
