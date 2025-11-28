package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Categoria;
import com.example.ElectroMarket.repository.CategoriaRepository;
import com.example.ElectroMarket.repository.ProductoRepository;
import com.example.ElectroMarket.exception.BadRequestException;
import com.example.ElectroMarket.service.CategoriaService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Override
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        return categoriaRepository.findById(id);
    }

    @Override
    public Categoria guardar(Categoria categoria) {
        // Validar que no exista una categoría con el mismo nombre
        if (categoria.getNombre() != null && !categoria.getNombre().isBlank()) {
            var existeCategoria = categoriaRepository.findByNombreIgnoreCase(categoria.getNombre());
            if (existeCategoria.isPresent()) {
                throw new BadRequestException("Ya existe una categoría con el nombre '" + categoria.getNombre() + "'.");
            }
        }
        
        return categoriaRepository.save(categoria);
    }

    @Override
    public Categoria actualizar(Long id, Categoria categoria) {
        return categoriaRepository.findById(id)
                .map(c -> {
                    c.setNombre(categoria.getNombre());
                    return categoriaRepository.save(c);
                }).orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
    }

    @Override
    public void eliminar(Long id) {
        var productos = productoRepository.findByCategoria_IdCategoria(id);
        
        if (productos != null && !productos.isEmpty()) {
            throw new BadRequestException("No se puede eliminar la categoría: existen " + productos.size() + " producto(s) asociado(s).");
        }

        categoriaRepository.deleteById(id);
    }
}
