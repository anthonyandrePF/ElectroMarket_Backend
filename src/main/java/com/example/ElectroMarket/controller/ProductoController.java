package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.model.Producto;
import com.example.ElectroMarket.model.Categoria;
import com.example.ElectroMarket.model.Proveedor;
import com.example.ElectroMarket.model.Marca;
import com.example.ElectroMarket.model.ProductoImagen;
import com.example.ElectroMarket.dto.ProductoRequest;
import com.example.ElectroMarket.service.ProductoService;
import com.example.ElectroMarket.service.CategoriaService;
import com.example.ElectroMarket.service.ProveedorService;
import com.example.ElectroMarket.service.MarcaService;
import com.example.ElectroMarket.service.ProductoImagenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional; // <-- agregado

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ProductoController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final ProveedorService proveedorService;
    private final MarcaService marcaService;
    private final ProductoImagenService productoImagenService;

    @GetMapping
    public ResponseEntity<List<Producto>> listar() {
        List<Producto> productos = productoService.listar();
        // ✅ Las imágenes se cargarán automáticamente gracias a la relación
        return ResponseEntity.ok(productos);
    }

  @GetMapping("/{id}")
    public ResponseEntity<Producto> obtener(@PathVariable Long id) {
        return productoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/imagenes")
    public ResponseEntity<List<ProductoImagen>> obtenerImagenes(@PathVariable Long id) {
        List<ProductoImagen> imagenes = productoImagenService.listarPorProducto(id);
        return ResponseEntity.ok(imagenes);
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody ProductoRequest request) {
        try {
            // Validaciones básicas
            if (request.getPrecio() == null || request.getPrecio().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body("El precio debe ser mayor a 0");
            }
            if (request.getStock() == null || request.getStock() < 0) {
                return ResponseEntity.badRequest().body("El stock no puede ser negativo");
            }

            // Buscar las entidades relacionadas
            Categoria categoria = categoriaService.buscarPorId(request.getIdCategoria())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            
            Proveedor proveedor = proveedorService.buscarPorId(request.getIdProveedor())
                    .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
            
            Marca marca = marcaService.buscarPorId(request.getIdMarca())
                    .orElseThrow(() -> new RuntimeException("Marca no encontrada"));

            // Crear producto
            Producto producto = Producto.builder()
                    .nombre(request.getNombre())
                    .descripcion(request.getDescripcion())
                    .precio(request.getPrecio())
                    .stock(request.getStock())
                    .categoria(categoria)
                    .proveedor(proveedor)
                    .marca(marca)
                    .build();

            Producto creado = productoService.guardar(producto);

            // Guardar imágenes si se proporcionaron
            if (request.getImagenes() != null && !request.getImagenes().isEmpty()) {
                for (int i = 0; i < request.getImagenes().size(); i++) {
                    String url = request.getImagenes().get(i);
                    if (url != null && !url.trim().isEmpty()) {
                        String esPrincipal = (request.getImagenPrincipal() != null && 
                                            request.getImagenPrincipal() == i) ? "S" : "N";
                        
                        ProductoImagen imagen = ProductoImagen.builder()
                                .producto(creado)
                                .urlImagen(url.trim())
                                .principal(esPrincipal)
                                .build();
                        
                        productoImagenService.guardar(imagen);
                    }
                }
            }

            return ResponseEntity.ok(creado);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear producto: " + e.getMessage());
        }
    }




    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody ProductoRequest request) {
        try {
            // Validaciones básicas
            if (request.getPrecio() == null || request.getPrecio().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body("El precio debe ser mayor a 0");
            }
            if (request.getStock() == null || request.getStock() < 0) {
                return ResponseEntity.badRequest().body("El stock no puede ser negativo");
            }

            // Buscar producto existente
            Producto productoExistente = productoService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            // Buscar las entidades relacionadas
            Categoria categoria = categoriaService.buscarPorId(request.getIdCategoria())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            
            Proveedor proveedor = proveedorService.buscarPorId(request.getIdProveedor())
                    .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
            
            Marca marca = marcaService.buscarPorId(request.getIdMarca())
                    .orElseThrow(() -> new RuntimeException("Marca no encontrada"));

            // Actualizar producto
            productoExistente.setNombre(request.getNombre());
            productoExistente.setDescripcion(request.getDescripcion());
            productoExistente.setPrecio(request.getPrecio());
            productoExistente.setStock(request.getStock());
            productoExistente.setCategoria(categoria);
            productoExistente.setProveedor(proveedor);
            productoExistente.setMarca(marca);

            Producto actualizado = productoService.guardar(productoExistente);

            // Eliminar imágenes existentes y guardar nuevas
            if (request.getImagenes() != null) {
                productoImagenService.eliminarPorProducto(id);
                
                for (int i = 0; i < request.getImagenes().size(); i++) {
                    String url = request.getImagenes().get(i);
                    if (url != null && !url.trim().isEmpty()) {
                        String esPrincipal = (request.getImagenPrincipal() != null && 
                                            request.getImagenPrincipal() == i) ? "S" : "N";
                        
                        ProductoImagen imagen = ProductoImagen.builder()
                                .producto(actualizado)
                                .urlImagen(url.trim())
                                .principal(esPrincipal)
                                .build();
                        
                        productoImagenService.guardar(imagen);
                    }
                }
            }

            return ResponseEntity.ok(actualizado);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar producto: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Transactional // <-- borrar imágenes y producto en la misma transacción
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            // primero eliminar imágenes relacionadas (consulta @Modifying)
            productoImagenService.eliminarPorProducto(id);
            // luego eliminar el producto
            productoService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al eliminar producto: " + e.getMessage());
        }
    }


    // Endpoint adicional para obtener solo la imagen principal
    @GetMapping("/{id}/imagen-principal")
    public ResponseEntity<ProductoImagen> obtenerImagenPrincipal(@PathVariable Long id) {
        return productoImagenService.buscarImagenPrincipal(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}