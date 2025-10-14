package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.dto.LoginRequest;
import com.example.ElectroMarket.dto.UsuarioRequest;
import com.example.ElectroMarket.model.Usuario;
import com.example.ElectroMarket.model.Rol;
import com.example.ElectroMarket.service.UsuarioService;
import com.example.ElectroMarket.service.RolService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UsuarioService usuarioService;
    private final RolService rolService;

    // ✅ MÉTODO DE PRUEBA - AGREGAR ESTO
    @GetMapping("/test")
    public String test() {
        return "Backend funcionando correctamente!";
    }

    // LOGIN para usuarios del sistema (solo rol Admin)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Buscar usuario por correo
            Usuario usuario = usuarioService.buscarPorCorreo(loginRequest.getCorreo())
                    .orElse(null);

            if (usuario == null) {
                return ResponseEntity.status(401).body("Usuario no encontrado");
            }

            // Validar contraseña
            if (!usuario.getContrasena().equals(loginRequest.getContrasena())) {
                return ResponseEntity.status(401).body("Contraseña incorrecta");
            }

            // Validar que sea Admin (rol 1)
            if (!usuario.getRol().getIdRol().equals(1L)) {
                return ResponseEntity.status(403).body("Acceso denegado: solo administradores");
            }

            // Respuesta exitosa
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Login exitoso");
            response.put("usuario", usuario);
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error interno del servidor");
        }
    }

    // REGISTRO para nuevos usuarios del sistema (siempre con rol Admin - 1)
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody UsuarioRequest request) {
        try {
            // Verificar si el correo ya existe
            if (usuarioService.buscarPorCorreo(request.getCorreo()).isPresent()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "El correo ya está registrado");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // Buscar rol Admin (ID 1)
            Rol rolAdmin = rolService.buscarPorId(1L)
                    .orElseThrow(() -> new RuntimeException("Rol Admin no encontrado"));

            // Crear nuevo usuario con rol Admin
            Usuario usuario = Usuario.builder()
                    .nombre(request.getNombre())
                    .correo(request.getCorreo())
                    .contrasena(request.getContrasena())
                    .rol(rolAdmin)
                    .build();

            // Guardar usuario
            Usuario usuarioCreado = usuarioService.guardar(usuario);

            // Respuesta exitosa
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Usuario registrado exitosamente");
            response.put("usuario", usuarioCreado);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error interno del servidor: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}