package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.model.Producto;
import com.example.ElectroMarket.model.Categoria;
import com.example.ElectroMarket.model.ProductoImagen;
import com.example.ElectroMarket.model.Proveedor;
import com.example.ElectroMarket.model.Marca;
import com.example.ElectroMarket.dto.ProductoRequest;
import com.example.ElectroMarket.service.ProductoService;
import com.example.ElectroMarket.service.CategoriaService;
import com.example.ElectroMarket.service.ProductoImagenService;
import com.example.ElectroMarket.service.DetalleVentaService;
import com.example.ElectroMarket.service.ProveedorService;
import com.example.ElectroMarket.service.MarcaService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ProductoController {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final ProductoImagenService productoImagenService;
    private final DetalleVentaService detalleVentaService;
    private final ProveedorService proveedorService;
    private final MarcaService marcaService;

    @GetMapping
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(productoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtener(@PathVariable Long id) {
        return productoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/imagenes")
    public ResponseEntity<List<ProductoImagen>> obtenerImagenes(@PathVariable Long id) {
        return ResponseEntity.ok(productoImagenService.listarPorProducto(id));
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody ProductoRequest request) {
        try {
            if (request.getPrecio() == null || request.getPrecio().compareTo(java.math.BigDecimal.ZERO) <= 0)
                throw new RuntimeException("El precio debe ser mayor a cero");

            if (request.getStock() == null || request.getStock() < 0)
                throw new RuntimeException("El stock no puede ser negativo");

            Categoria categoria = categoriaService.buscarPorId(request.getIdCategoria())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

            Proveedor proveedor = proveedorService.buscarPorId(request.getIdProveedor())
                    .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));

            Marca marca = marcaService.buscarPorId(request.getMarca())
                    .orElseThrow(() -> new RuntimeException("Marca no encontrada"));

            Producto producto = Producto.builder()
                    .nombre(request.getNombre())
                    .descripcion(request.getDescripcion())
                    .precio(request.getPrecio())
                    .stock(request.getStock())
                    .categoria(categoria)
                    .proveedor(proveedor)
                    .marca(marca) // ✅ Asignar la marca correctamente
                    .build();

            Producto creado = productoService.guardar(producto);

            if (request.getImagenes() != null) {
                for (String urlImagen : request.getImagenes()) {
                    ProductoImagen imagen = ProductoImagen.builder()
                            .urlImagen(urlImagen)
                            .producto(creado)
                            .build();
                    productoImagenService.guardar(imagen);
                }
            }

            return ResponseEntity.ok(creado);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody ProductoRequest request) {
        try {
            if (request.getPrecio() == null || request.getPrecio().compareTo(java.math.BigDecimal.ZERO) <= 0)
                return ResponseEntity.badRequest().body("El precio debe ser mayor a 0");

            if (request.getStock() == null || request.getStock() < 0)
                return ResponseEntity.badRequest().body("El stock no puede ser negativo");

            Producto productoExistente = productoService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            Categoria categoria = categoriaService.buscarPorId(request.getIdCategoria())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

            Proveedor proveedor = proveedorService.buscarPorId(request.getIdProveedor())
                    .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));

            productoExistente.setNombre(request.getNombre());
            productoExistente.setDescripcion(request.getDescripcion());
            productoExistente.setPrecio(request.getPrecio());
            productoExistente.setStock(request.getStock());
            productoExistente.setCategoria(categoria);
            productoExistente.setProveedor(proveedor);
            Marca marca = marcaService.buscarPorId(request.getMarca())
                    .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
            productoExistente.setMarca(marca);

            Producto actualizado = productoService.guardar(productoExistente);

            productoImagenService.eliminarPorProducto(id);

            if (request.getImagenes() != null) {
                for (int i = 0; i < request.getImagenes().size(); i++) {
                    String url = request.getImagenes().get(i);
                    if (url != null && !url.trim().isEmpty()) {

                        String esPrincipal = (request.getImagenPrincipal() != null &&
                                request.getImagenPrincipal() == i) ? "S" : "N";
                        ProductoImagen imagen = ProductoImagen.builder()
                                .urlImagen(url)
                                .producto(actualizado)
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
    @Transactional
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            productoImagenService.eliminarPorProducto(id);
            detalleVentaService.eliminarPorProducto(id);
            productoService.eliminar(id);

            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al eliminar producto: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/marca")
    public ResponseEntity<String> obtenerNombreMarca(@PathVariable Long id) {
        return productoService.buscarPorId(id)
                .map(producto -> ResponseEntity.ok(producto.getMarca().getNombre()))
                .orElse(ResponseEntity.notFound().build());
    }
}
