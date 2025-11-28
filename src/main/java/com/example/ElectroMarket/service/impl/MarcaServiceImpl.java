package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Marca;
import com.example.ElectroMarket.repository.MarcaRepository;
import com.example.ElectroMarket.repository.ProductoRepository;
import com.example.ElectroMarket.exception.BadRequestException;
import com.example.ElectroMarket.service.MarcaService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MarcaServiceImpl implements MarcaService {

    private final MarcaRepository marcaRepository;
    private final ProductoRepository productoRepository;

    @Override
    public List<Marca> listar() {
        return marcaRepository.findAll();
    }

    @Override
    public Optional<Marca> buscarPorId(Long id) {
        return marcaRepository.findById(id);
    }

    @Override
    public Marca guardar(Marca marca) {
        // Validar que no exista una marca con el mismo nombre
        if (marca.getNombre() != null && !marca.getNombre().isBlank()) {
            var existeMarca = marcaRepository.findByNombreIgnoreCase(marca.getNombre());
            if (existeMarca.isPresent()) {
                throw new BadRequestException("Ya existe una marca con el nombre '" + marca.getNombre() + "'.");
            }
        }
        
        return marcaRepository.save(marca);
    }

    @Override
    public Marca actualizar(Long id, Marca marca) {
        return marcaRepository.findById(id)
                .map(m -> {
                    m.setNombre(marca.getNombre());
                    return marcaRepository.save(m);
                }).orElseThrow(() -> new RuntimeException("Marca no encontrada"));
    }

    @Override
    public void eliminar(Long id) {
        var productos = productoRepository.findByMarca_Nombre(marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada")).getNombre());
        
        if (productos != null && !productos.isEmpty()) {
            throw new BadRequestException("No se puede eliminar la marca: existen " + productos.size() + " producto(s) asociado(s).");
        }

        marcaRepository.deleteById(id);
    }
}

