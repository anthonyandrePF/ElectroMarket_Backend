package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Rol;
import com.example.ElectroMarket.repository.RolRepository;
import com.example.ElectroMarket.service.RolService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RolServiceImpl implements RolService {

    private final RolRepository rolRepository;

    @Override
    public List<Rol> listar() {
        return rolRepository.findAll();
    }

    @Override
    public Optional<Rol> buscarPorId(Long id) {
        return rolRepository.findById(id);
    }

    @Override
    public Rol guardar(Rol rol) {
        return rolRepository.save(rol);
    }

    @Override
    public Rol actualizar(Long id, Rol rol) {
        return rolRepository.findById(id)
                .map(r -> {
                    r.setNombre(rol.getNombre());
                    return rolRepository.save(r);
                }).orElseThrow(() -> new RuntimeException("Rol no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        rolRepository.deleteById(id);
    }
}
