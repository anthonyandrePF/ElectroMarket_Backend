package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Marca;
import com.example.ElectroMarket.repository.MarcaRepository;
import com.example.ElectroMarket.service.MarcaService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MarcaServiceImpl implements MarcaService {

    private final MarcaRepository marcaRepository;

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
        marcaRepository.deleteById(id);
    }
}
