package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.model.Usuario;
import com.example.ElectroMarket.model.Rol;
import com.example.ElectroMarket.service.UsuarioService;
import com.example.ElectroMarket.service.RolService;
import com.example.ElectroMarket.dto.UsuarioRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class UsuarioController {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);

    private final UsuarioService usuarioService;
    private final RolService rolService;

    @GetMapping
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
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
        // Buscar rol por id
        if (request.getRol() == null || request.getRol().getIdRol() == null) {
            logger.warn("Rol ausente en request");
            return ResponseEntity.badRequest().body("Rol ausente en request");
        }
        Long rolId = request.getRol().getIdRol();
        logger.info("Buscando rol id={}...", rolId);
        Rol rol = rolService.buscarPorId(rolId).orElse(null);
        if (rol == null) {
            logger.warn("Rol no encontrado: id={}", rolId);
            return ResponseEntity.badRequest().body("Rol no encontrado: id=" + rolId);
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setCorreo(request.getCorreo());
        usuario.setContrasena(request.getContrasena());
        usuario.setRol(rol);

        logger.info("Guardando usuario en BD... (inicio)");
        Usuario creado = usuarioService.guardar(usuario);
        logger.info("Usuario guardado con id={}", creado.getIdUsuario());
        return ResponseEntity.created(java.net.URI.create("/api/usuarios/" + creado.getIdUsuario())).body(creado.getIdUsuario());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        return ResponseEntity.ok(usuarioService.actualizar(id, usuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
