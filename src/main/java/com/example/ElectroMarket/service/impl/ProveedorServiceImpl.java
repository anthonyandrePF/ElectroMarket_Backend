package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Proveedor;
import com.example.ElectroMarket.repository.ProveedorRepository;
import com.example.ElectroMarket.service.ProveedorService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProveedorServiceImpl implements ProveedorService {

    private final ProveedorRepository proveedorRepository;

    @Override
    public List<Proveedor> listar() {
        return proveedorRepository.findAll();
    }

    @Override
    public Optional<Proveedor> buscarPorId(Long id) {
        return proveedorRepository.findById(id);
    }

    @Override
    public Proveedor guardar(Proveedor proveedor) {
        return proveedorRepository.save(proveedor);
    }

    @Override
    public Proveedor actualizar(Long id, Proveedor proveedor) {
        return proveedorRepository.findById(id)
                .map(p -> {
                    p.setNombre(proveedor.getNombre());
                    p.setDireccion(proveedor.getDireccion());
                    p.setTelefono(proveedor.getTelefono());
                    p.setUsuario(proveedor.getUsuario());
                    return proveedorRepository.save(p);
                }).orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        proveedorRepository.deleteById(id);
    }
}
