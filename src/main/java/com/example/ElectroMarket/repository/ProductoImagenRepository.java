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

    // Obtener todas las imágenes de un producto
    List<ProductoImagen> findByProductoIdProducto(Long idProducto);

    // Obtener la imagen principal
    @Query("SELECT pi FROM ProductoImagen pi WHERE pi.producto.idProducto = ?1 AND pi.principal = 'S'")
    Optional<ProductoImagen> findImagenPrincipalByProductoId(Long idProducto);

    // Eliminar todas las imágenes de un producto
    @Modifying
    @Query("DELETE FROM ProductoImagen pi WHERE pi.producto.idProducto = ?1")
    void deleteByProductoId(Long idProducto);

    // Quitar principal a todas las imágenes de un producto
    @Modifying
    @Query("UPDATE ProductoImagen pi SET pi.principal = 'N' WHERE pi.producto.idProducto = ?1 AND pi.principal = 'S'")
    void resetImagenPrincipal(Long idProducto);
}
