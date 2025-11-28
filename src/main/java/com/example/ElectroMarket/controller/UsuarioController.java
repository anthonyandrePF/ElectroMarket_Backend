package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.model.Usuario;
import com.example.ElectroMarket.model.Rol;
import com.example.ElectroMarket.service.UsuarioService;
import com.example.ElectroMarket.service.ClienteService;
import com.example.ElectroMarket.service.RolService;
import com.example.ElectroMarket.dto.UsuarioRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class UsuarioController {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);

    private final UsuarioService usuarioService;
    private final ClienteService clienteService;
    private final RolService rolService;

    @GetMapping
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @GetMapping("/vendedores")
    public ResponseEntity<List<Usuario>> listarVendedores() {
        return ResponseEntity.ok(usuarioService.listarPorRol("Vendedor"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtener(@PathVariable Long id) {
        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Object> crear(@RequestBody UsuarioRequest request) {
        logger.info("POST /api/usuarios recibida: correo={}", request.getCorreo());

        // Verificar si el correo ya existe en usuarios
        if (usuarioService.buscarPorCorreo(request.getCorreo()).isPresent()) {
            return ResponseEntity.badRequest().body("⚠️ El correo ya está registrado por otro usuario");
        }

        // Verificar si el correo ya existe en clientes
        if (clienteService.buscarPorCorreo(request.getCorreo()).isPresent()) {
            return ResponseEntity.badRequest().body("⚠️ El correo ya está registrado por un cliente");
        }

        // Buscar rol por id si se envía, si no usar Admin (ID 1)
        Rol rolAsignado;
        if (request.getIdRol() != null) {
            rolAsignado = rolService.buscarPorId(request.getIdRol())
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + request.getIdRol()));
        } else {
            rolAsignado = rolService.buscarPorId(1L)
                .orElseThrow(() -> new RuntimeException("Rol Admin no encontrado"));
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setCorreo(request.getCorreo());
        usuario.setContrasena(request.getContrasena()); // ✅ el encriptado ahora se hace en el servicio
        usuario.setRol(rolAsignado);
        // Estado activo/inactivo: usar valor enviado o por defecto 'S'
        usuario.setActivo(request.getActivo() != null ? request.getActivo() : "S");

        logger.info("Guardando usuario en BD...");
        Usuario creado = usuarioService.guardar(usuario);
        logger.info("Usuario guardado con id={}", creado.getIdUsuario());

        return ResponseEntity.ok(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody UsuarioRequest request) {
        try {
            logger.info("PUT /api/usuarios/{} recibida", id);

            // Buscar usuario existente
            Usuario usuarioExistente = usuarioService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));

            // Verificar si el correo ya existe en otro usuario o cliente
            if (!usuarioExistente.getCorreo().equals(request.getCorreo())) {
                Optional<Usuario> usuarioConMismoCorreo = usuarioService.buscarPorCorreo(request.getCorreo());
                if (usuarioConMismoCorreo.isPresent() && !usuarioConMismoCorreo.get().getIdUsuario().equals(id)) {
                    return ResponseEntity.badRequest().body("⚠️ El correo ya está en uso por otro usuario");
                }
                
                // Verificar también en clientes
                if (clienteService.buscarPorCorreo(request.getCorreo()).isPresent()) {
                    return ResponseEntity.badRequest().body("⚠️ El correo ya está registrado por un cliente");
                }
            }

            // Actualizar datos básicos
            usuarioExistente.setNombre(request.getNombre());
            usuarioExistente.setCorreo(request.getCorreo());

            // ✅ Contraseña actualizada solo si se envía
            if (request.getContrasena() != null && !request.getContrasena().trim().isEmpty()) {
                usuarioExistente.setContrasena(request.getContrasena());
                logger.info("Contraseña actualizada para usuario id={}", id);
            } else {
                logger.info("Contraseña no modificada para usuario id={}", id);
            }

            // Actualizar rol si se proporciona
            if (request.getIdRol() != null) {
                Rol nuevoRol = rolService.buscarPorId(request.getIdRol())
                        .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + request.getIdRol()));
                usuarioExistente.setRol(nuevoRol);
            }

            // Actualizar estado activo/inactivo si se envía
            if (request.getActivo() != null) {
                usuarioExistente.setActivo(request.getActivo());
            }

            Usuario actualizado = usuarioService.guardar(usuarioExistente);
            logger.info("Usuario actualizado exitosamente: id={}", id);

            return ResponseEntity.ok(actualizado);

        } catch (Exception e) {
            logger.error("Error al actualizar usuario: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Error al actualizar usuario: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            logger.info("DELETE /api/usuarios/{} recibida", id);

            // Verificar que el usuario existe
            Usuario usuario = usuarioService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));

            // Verificar que no sea el último admin
            List<Usuario> admins = usuarioService.listar().stream()
                    .filter(u -> u.getRol().getIdRol().equals(1L))
                    .collect(Collectors.toList());

            if (admins.size() <= 1 && usuario.getRol().getIdRol().equals(1L)) {
                return ResponseEntity.badRequest().body("No se puede eliminar el único administrador del sistema");
            }

            usuarioService.eliminar(id);
            logger.info("Usuario eliminado exitosamente: id={}", id);

            return ResponseEntity.ok().body("Usuario eliminado exitosamente");

        } catch (Exception e) {
            logger.error("Error al eliminar usuario: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Error al eliminar usuario: " + e.getMessage());
        }
    }
}
