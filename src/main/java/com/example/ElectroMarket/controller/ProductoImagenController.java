package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.model.ProductoImagen;
import com.example.ElectroMarket.service.ProductoImagenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/producto-imagenes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ProductoImagenController {

    private final ProductoImagenService productoImagenService;

    // Obtener imágenes de un producto
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<ProductoImagen>> listarPorProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(productoImagenService.listarPorProducto(productoId));
    }

    // Obtener imagen por ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductoImagen> obtener(@PathVariable Long id) {
        return productoImagenService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 🔥 AGREGAR IMAGEN A UN PRODUCTO (compatible con tu frontend)
    @PostMapping("/producto/{productoId}/agregar")
    public ResponseEntity<ProductoImagen> agregarImagen(
            @PathVariable Long productoId,
            @RequestBody ProductoImagen imagen
    ) {
        ProductoImagen creada = productoImagenService.agregarAProducto(productoId, imagen);
        return ResponseEntity.ok(creada);
    }

    // Actualizar imagen (url / principal)
    @PutMapping("/{id}")
    public ResponseEntity<ProductoImagen> actualizar(
            @PathVariable Long id,
            @RequestBody ProductoImagen productoImagen
    ) {
        return ResponseEntity.ok(productoImagenService.actualizar(id, productoImagen));
    }

    // Eliminar imagen por ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoImagenService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
