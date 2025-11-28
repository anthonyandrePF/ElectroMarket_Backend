package com.example.ElectroMarket.repository;

import com.example.ElectroMarket.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
    Optional<Proveedor> findByNombreIgnoreCase(String nombre);
    Optional<Proveedor> findByDireccion(String direccion);
    Optional<Proveedor> findByTelefono(String telefono);
}
