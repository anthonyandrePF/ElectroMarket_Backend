package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.Rol;
import java.util.List;
import java.util.Optional;

public interface RolService {
    List<Rol> listar();
    Optional<Rol> buscarPorId(Long id);
    Rol guardar(Rol rol);
    Rol actualizar(Long id, Rol rol);
    void eliminar(Long id);
}
