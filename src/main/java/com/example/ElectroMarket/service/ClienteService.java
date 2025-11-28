package com.example.ElectroMarket.service;

import com.example.ElectroMarket.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface ClienteService {
    List<Cliente> listar();
    Optional<Cliente> buscarPorId(Long id);
    Optional<Cliente> buscarPorCorreo(String correo);
    Optional<Cliente> buscarPorDni(String dni);
    Optional<Cliente> buscarPorTelefono(String telefono);
    Cliente guardar(Cliente cliente);
    Cliente actualizar(Long id, Cliente cliente);
    void eliminar(Long id);
}
