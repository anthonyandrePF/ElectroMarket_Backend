package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Proveedor;
import com.example.ElectroMarket.repository.ProveedorRepository;
import com.example.ElectroMarket.repository.ProductoRepository;
import com.example.ElectroMarket.repository.UsuarioRepository;
import com.example.ElectroMarket.repository.DetalleVentaRepository;
import com.example.ElectroMarket.exception.BadRequestException;
import com.example.ElectroMarket.service.ProveedorService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProveedorServiceImpl implements ProveedorService {

    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final DetalleVentaRepository detalleVentaRepository;

    /**
     * Valida que el teléfono sea un número Peruano válido:
     * - Debe empezar con 9
     * - Debe tener exactamente 9 dígitos
     */
    private void validatePeruvianPhone(String phone) {
        if (phone != null && !phone.isBlank()) {
            // Remover caracteres no numéricos
            String digits = phone.replaceAll("\\D", "");
            // Validar: debe empezar con 9 y tener exactamente 9 dígitos
            if (!digits.matches("^9\\d{8}$")) {
                throw new BadRequestException("El número debe comenzar con 9 y tener exactamente 9 dígitos.");
            }
        }
    }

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
        // Validaciones: el proveedor debe incluir usuario existente (idUsuario)
        if (proveedor.getUsuario() == null) {
            throw new BadRequestException("El proveedor debe incluir un campo 'usuario' con 'idUsuario'.");
        }
        if (proveedor.getUsuario().getIdUsuario() == null) {
            throw new BadRequestException("El campo 'usuario' debe incluir 'idUsuario'.");
        }

        // Validar que no exista un proveedor con el mismo nombre
        if (proveedor.getNombre() != null && !proveedor.getNombre().isBlank()) {
            var existeNombre = proveedorRepository.findByNombreIgnoreCase(proveedor.getNombre());
            if (existeNombre.isPresent()) {
                throw new BadRequestException("Ya existe un proveedor con el nombre '" + proveedor.getNombre() + "'.");
            }
        }

        // Validar que no exista un proveedor con la misma dirección
        if (proveedor.getDireccion() != null && !proveedor.getDireccion().isBlank()) {
            var existeDireccion = proveedorRepository.findByDireccion(proveedor.getDireccion());
            if (existeDireccion.isPresent()) {
                throw new BadRequestException("Ya existe un proveedor con la dirección '" + proveedor.getDireccion() + "'.");
            }
        }

        // Validar teléfono Peruano
        validatePeruvianPhone(proveedor.getTelefono());

        // Validar que no exista un proveedor con el mismo teléfono
        if (proveedor.getTelefono() != null && !proveedor.getTelefono().isBlank()) {
            var existeTelefono = proveedorRepository.findByTelefono(proveedor.getTelefono());
            if (existeTelefono.isPresent()) {
                throw new BadRequestException("Ya existe un proveedor con el teléfono '" + proveedor.getTelefono() + "'.");
            }
        }

        var uid = proveedor.getUsuario().getIdUsuario();
        var uOpt = usuarioRepository.findById(uid);
        if (uOpt.isEmpty()) {
            throw new BadRequestException("Usuario con idUsuario=" + uid + " no encontrado.");
        }

        // Asociar la instancia gestionada por JPA
        proveedor.setUsuario(uOpt.get());

        return proveedorRepository.save(proveedor);
    }

    @Override
    public Proveedor actualizar(Long id, Proveedor proveedor) {
        // Validar teléfono Peruano
        validatePeruvianPhone(proveedor.getTelefono());
        
        return proveedorRepository.findById(id)
                .map(p -> {
                    p.setNombre(proveedor.getNombre());
                    p.setDireccion(proveedor.getDireccion());
                    p.setTelefono(proveedor.getTelefono());
                    // Evitar sobrescribir el usuario existente con null desde el payload
                    if (proveedor.getUsuario() != null) {
                        p.setUsuario(proveedor.getUsuario());
                    }
                    return proveedorRepository.save(p);
                }).orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        eliminar(id, false);
    }

    @Override
    public void eliminar(Long id, boolean force) {
        var productos = productoRepository.findByProveedor_IdProveedor(id);
        
        if (productos != null && !productos.isEmpty()) {
            // Verificar si algún producto tiene ventas asociadas
            boolean tieneVentas = productos.stream()
                    .anyMatch(prod -> {
                        var detalles = detalleVentaRepository.findByProducto_IdProducto(prod.getIdProducto());
                        return detalles != null && !detalles.isEmpty();
                    });

            if (tieneVentas && !force) {
                throw new BadRequestException("No se puede eliminar el proveedor: existen ventas asociadas a sus productos. Use ?force=true para forzar la operación.");
            }

            if (tieneVentas && force) {
                throw new BadRequestException("No se puede eliminar de manera forzosa un proveedor que está afiliado a una venta. Debe eliminar las ventas asociadas primero.");
            }

            // Si no hay ventas, desvincular el proveedor de los productos
            for (var prod : productos) {
                prod.setProveedor(null);
            }
            productoRepository.saveAll(productos);
        }

        proveedorRepository.deleteById(id);
    }
}


