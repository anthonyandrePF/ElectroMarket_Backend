package com.example.ElectroMarket.repository;

import com.example.ElectroMarket.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    
    // ✅ Buscar por correo (case insensitive)
    @Query("SELECT c FROM Cliente c WHERE LOWER(c.correo) = LOWER(:correo)")
    Optional<Cliente> findByCorreo(@Param("correo") String correo);
    
    // ✅ Verificar si existe un cliente con el correo
    boolean existsByCorreo(String correo);
    
    // ✅ Buscar por DNI
    Optional<Cliente> findByDni(String dni);
    
    // ✅ Verificar si existe un cliente con el DNI
    boolean existsByDni(String dni);
    
    // ✅ Buscar por teléfono
    Optional<Cliente> findByTelefono(String telefono);
    
    // ✅ Verificar si existe un cliente con el teléfono
    boolean existsByTelefono(String telefono);
}