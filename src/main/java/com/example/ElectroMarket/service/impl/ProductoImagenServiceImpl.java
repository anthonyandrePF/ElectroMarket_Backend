package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Producto;
import com.example.ElectroMarket.model.ProductoImagen;
import com.example.ElectroMarket.repository.ProductoImagenRepository;
import com.example.ElectroMarket.repository.ProductoRepository;
import com.example.ElectroMarket.service.ProductoImagenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductoImagenServiceImpl implements ProductoImagenService {

    private final ProductoImagenRepository productoImagenRepository;
    private final ProductoRepository productoRepository;

    @Override
    public List<ProductoImagen> listarPorProducto(Long idProducto) {
        return productoImagenRepository.findByProductoIdProducto(idProducto);
    }

    @Override
    public Optional<ProductoImagen> buscarPorId(Long id) {
        return productoImagenRepository.findById(id);
    }

    @Override
    public Optional<ProductoImagen> buscarImagenPrincipal(Long idProducto) {
        return productoImagenRepository.findImagenPrincipalByProductoId(idProducto);
    }

    @Override
    public ProductoImagen guardar(ProductoImagen productoImagen) {
        return productoImagenRepository.save(productoImagen);
    }

    @Override
    public ProductoImagen actualizar(Long id, ProductoImagen productoImagen) {
        return productoImagenRepository.findById(id)
                .map(imagen -> {
                    imagen.setUrlImagen(productoImagen.getUrlImagen());
                    imagen.setPrincipal(productoImagen.getPrincipal());
                    return productoImagenRepository.save(imagen);
                })
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));
    }

    @Override
    public void eliminarPorProducto(Long idProducto) {
        productoImagenRepository.deleteByProductoId(idProducto);
    }

    @Override
    public void eliminar(Long id) {
        productoImagenRepository.deleteById(id);
    }

    /**
     * 🚀 Agregar imagen a un producto específico
     */
    @Override
    public ProductoImagen agregarAProducto(Long productoId, ProductoImagen imagen) {

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        imagen.setProducto(producto);

        // Si viene marcada como principal, quitamos la anterior
        if ("S".equals(imagen.getPrincipal())) {
            quitarPrincipal(productoId);
        }

        return productoImagenRepository.save(imagen);
    }

    /**
     * 🔥 Establecer una imagen como principal
     */
    @Override
    public void establecerPrincipal(Long imagenId) {

        ProductoImagen imagen = productoImagenRepository.findById(imagenId)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada"));

        Long productoId = imagen.getProducto().getIdProducto();

        // Quitar cualquier principal existente
        quitarPrincipal(productoId);

        imagen.setPrincipal("S");
        productoImagenRepository.save(imagen);
    }

    /**
     * ❌ Quitar principal a todas las imágenes de un producto
     */
    @Override
    public void quitarPrincipal(Long productoId) {

        List<ProductoImagen> imagenes = productoImagenRepository.findByProductoIdProducto(productoId);

        boolean necesitaGuardar = false;

        for (ProductoImagen img : imagenes) {
            if ("S".equals(img.getPrincipal())) {
                img.setPrincipal("N");
                necesitaGuardar = true;
            }
        }

        // Guardar solo si hubo cambios
        if (necesitaGuardar) {
            productoImagenRepository.saveAll(imagenes);
        }
    }
}
