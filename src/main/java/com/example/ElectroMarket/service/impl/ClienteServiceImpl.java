package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.exception.BadRequestException;
import com.example.ElectroMarket.model.Cliente;
import com.example.ElectroMarket.repository.ClienteRepository;
import com.example.ElectroMarket.service.ClienteService;
import com.example.ElectroMarket.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioService usuarioService;
    private static final Pattern DNI_PATTERN = Pattern.compile("^\\d{8}$");
    private static final Pattern TELEFONO_PATTERN = Pattern.compile("^\\d{1,9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    @Override
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    @Override
    public Optional<Cliente> buscarPorCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            return Optional.empty();
        }
        return clienteRepository.findByCorreo(correo.trim().toLowerCase());
    }

    @Override
    public Optional<Cliente> buscarPorDni(String dni) {
        if (dni == null || dni.isBlank()) {
            return Optional.empty();
        }
        // Normalizar DNI: solo dígitos
        String dniNormalizado = dni.replaceAll("\\D", "");
        return clienteRepository.findByDni(dniNormalizado);
    }

    @Override
    public Optional<Cliente> buscarPorTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            return Optional.empty();
        }
        // Normalizar teléfono: solo dígitos
        String telefonoNormalizado = telefono.replaceAll("\\D", "");
        return clienteRepository.findByTelefono(telefonoNormalizado);
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        if (cliente.getCorreo() != null) {
            cliente.setCorreo(cliente.getCorreo().trim().toLowerCase());
        }
        sanitizeAndValidate(cliente);
        return clienteRepository.save(cliente);
    }

    @Override
    public Cliente actualizar(Long id, Cliente cliente) {
        return clienteRepository.findById(id)
                .map(c -> {
                    if (cliente.getNombre() != null && !cliente.getNombre().isBlank()) {
                        c.setNombre(cliente.getNombre());
                    }
                    if (cliente.getApellido() != null && !cliente.getApellido().isBlank()) {
                        c.setApellido(cliente.getApellido());
                    }
                    // ✅ Permitir actualizar correo con validaciones
                    if (cliente.getCorreo() != null && !cliente.getCorreo().isBlank()) {
                        String nuevoCorreo = cliente.getCorreo().trim().toLowerCase();
                        String correoActual = c.getCorreo() != null ? c.getCorreo().trim().toLowerCase() : "";
                        
                        // Validar formato de correo
                        if (!EMAIL_PATTERN.matcher(nuevoCorreo).matches()) {
                            throw new BadRequestException("El formato del correo electrónico no es válido");
                        }
                        
                        // Solo actualizar si el correo es realmente diferente (ignorando mayúsculas/minúsculas)
                        if (!nuevoCorreo.equals(correoActual)) {
                            // Verificar si otro cliente ya tiene este correo
                            Optional<Cliente> clienteConCorreo = clienteRepository.findByCorreo(nuevoCorreo);
                            if (clienteConCorreo.isPresent() && !clienteConCorreo.get().getIdCliente().equals(id)) {
                                throw new BadRequestException("El correo electrónico ya está registrado por otro cliente");
                            }
                            
                            // Verificar si un usuario (admin) ya tiene este correo
                            if (usuarioService.buscarPorCorreo(nuevoCorreo).isPresent()) {
                                throw new BadRequestException("El correo electrónico ya está registrado por otro usuario");
                            }
                            
                            // Solo actualizar si el correo es diferente
                            c.setCorreo(nuevoCorreo);
                        }
                        // Si el correo es el mismo (ignorando mayúsculas/minúsculas), no hacer nada
                    }
                    if (cliente.getDireccion() != null && !cliente.getDireccion().isBlank()) {
                        c.setDireccion(cliente.getDireccion());
                    }
                    // ✅ Validar teléfono duplicado al actualizar
                    if (cliente.getTelefono() != null) {
                        String nuevoTelefono = sanitizeTelefono(cliente.getTelefono());
                        String telefonoActual = c.getTelefono() != null ? c.getTelefono() : "";
                        
                        // Solo actualizar si el teléfono es diferente
                        if (!nuevoTelefono.equals(telefonoActual)) {
                            // Verificar si otro cliente ya tiene este teléfono
                            Optional<Cliente> clienteConTelefono = clienteRepository.findByTelefono(nuevoTelefono);
                            if (clienteConTelefono.isPresent() && !clienteConTelefono.get().getIdCliente().equals(id)) {
                                throw new BadRequestException("El teléfono ya está registrado por otro cliente");
                            }
                            
                            c.setTelefono(nuevoTelefono);
                        }
                        // Si el teléfono es el mismo, no hacer nada
                    }
                    // ✅ DNI no se puede modificar - es un campo inmutable
                    // if (cliente.getDni() != null && !cliente.getDni().isBlank() && !cliente.getDni().equals(c.getDni())) {
                    //     c.setDni(sanitizeDni(cliente.getDni()));
                    // }
                    if (cliente.getContrasena() != null && !cliente.getContrasena().isBlank()) {
                        c.setContrasena(cliente.getContrasena());
                    }
                    if (cliente.getRol() != null) {
                        c.setRol(cliente.getRol());
                    }
                    return clienteRepository.save(c);
                }).orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        clienteRepository.deleteById(id);
    }

    private void sanitizeAndValidate(Cliente cliente) {
        if (cliente.getDni() == null || cliente.getDni().isBlank()) {
            throw new BadRequestException("El DNI es obligatorio");
        }
        cliente.setDni(sanitizeDni(cliente.getDni()));
        if (cliente.getTelefono() != null && !cliente.getTelefono().isBlank()) {
            cliente.setTelefono(sanitizeTelefono(cliente.getTelefono()));
        } else {
            cliente.setTelefono(null);
        }
    }

    private String sanitizeDni(String value) {
        String digits = value.replaceAll("\\D", "");
        if (!DNI_PATTERN.matcher(digits).matches()) {
            throw new BadRequestException("El DNI debe contener exactamente 8 dígitos numéricos");
        }
        return digits;
    }

    private String sanitizeTelefono(String value) {
        if (value == null) {
            return null;
        }
        String digits = value.replaceAll("\\D", "");
        if (!digits.isBlank() && !TELEFONO_PATTERN.matcher(digits).matches()) {
            throw new BadRequestException("El teléfono solo admite números (máximo 9 dígitos)");
        }
        return digits.isBlank() ? null : digits;
    }
}