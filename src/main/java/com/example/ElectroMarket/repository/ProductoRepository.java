package com.example.ElectroMarket.repository;

import com.example.ElectroMarket.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByCategoria_IdCategoria(Long idCategoria);

    // ahora proveedor es texto
    List<Producto> findByProveedor_IdProveedor(Long idProveedor);

    List<Producto> findByMarca_Nombre(String nombre);
}
