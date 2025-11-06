package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.dto.LoginRequest;
import com.example.ElectroMarket.dto.UsuarioRequest;
import com.example.ElectroMarket.model.Usuario;
import com.example.ElectroMarket.model.Rol;
import com.example.ElectroMarket.service.UsuarioService;
import com.example.ElectroMarket.service.RolService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final PasswordEncoder passwordEncoder;

    // ✅ Endpoint de prueba para verificar conexión
    @GetMapping("/test")
    public String test() {
        return "✅ Backend funcionando correctamente!";
    }

    // ✅ LOGIN (POST)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Buscar usuario por correo
            Usuario usuario = usuarioService.buscarPorCorreo(loginRequest.getCorreo()).orElse(null);

            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "❌ Usuario no encontrado"));
            }

            // Verificar contraseña (usa BCrypt si está encriptada)
            boolean contrasenaValida = passwordEncoder.matches(
                    loginRequest.getContrasena(),
                    usuario.getContrasena());

            if (!contrasenaValida) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "❌ Contraseña incorrecta"));
            }

            // ✅ Si deseas permitir acceso a todos (no solo admin), comenta este bloque:
            if (usuario.getRol() == null || usuario.getRol().getIdRol() == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "⚠️ El usuario no tiene un rol asignado"));
            }

            if (!usuario.getRol().getIdRol().equals(1L)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "🚫 Acceso denegado: solo administradores"));
            }

            // ✅ Login exitoso
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "✅ Login exitoso");
            response.put("usuario", Map.of(
                    "id", usuario.getIdUsuario(),
                    "nombre", usuario.getNombre(),
                    "correo", usuario.getCorreo(),
                    "rol", usuario.getRol().getNombre()));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "⚠️ Error interno del servidor: " + e.getMessage()));
        }
    }

    // ✅ REGISTRO (POST)
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody UsuarioRequest request) {
        try {
            if (usuarioService.buscarPorCorreo(request.getCorreo()).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ El correo ya está registrado"));
            }

            Rol rolAdmin = rolService.buscarPorId(1L)
                    .orElseThrow(() -> new RuntimeException("❌ Rol Admin no encontrado"));

            Usuario usuario = Usuario.builder()
                    .nombre(request.getNombre())
                    .correo(request.getCorreo())
                    .contrasena(passwordEncoder.encode(request.getContrasena()))
                    .rol(rolAdmin)
                    .build();

            Usuario usuarioCreado = usuarioService.guardar(usuario);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "✅ Usuario registrado exitosamente");
            response.put("usuario", Map.of(
                    "id", usuarioCreado.getIdUsuario(),
                    "nombre", usuarioCreado.getNombre(),
                    "correo", usuarioCreado.getCorreo(),
                    "rol", usuarioCreado.getRol().getNombre()));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "⚠️ Error interno del servidor: " + e.getMessage()));
        }
    }

    // ✅ Para evitar el error "Request method 'GET' not supported"
    @GetMapping("/login")
    public ResponseEntity<String> loginGetHandler() {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body("⚠️ Este endpoint solo admite solicitudes POST para iniciar sesión.");
    }
}
