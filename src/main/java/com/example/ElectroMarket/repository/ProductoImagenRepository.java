package com.example.ElectroMarket.repository;

import com.example.ElectroMarket.model.ProductoImagen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoImagenRepository extends JpaRepository<ProductoImagen, Long> {
    
    List<ProductoImagen> findByProductoIdProducto(Long idProducto);
    
    @Query("SELECT pi FROM ProductoImagen pi WHERE pi.producto.idProducto = ?1 AND pi.principal = 'S'")
    Optional<ProductoImagen> findImagenPrincipalByProductoId(Long idProducto);
    
    @Modifying
    @Query("DELETE FROM ProductoImagen pi WHERE pi.producto.idProducto = ?1")
    void deleteByProductoId(Long idProducto);
    
    @Modifying
    @Query("UPDATE ProductoImagen pi SET pi.principal = 'N' WHERE pi.producto.idProducto = ?1")
    void resetImagenPrincipal(Long idProducto);
}