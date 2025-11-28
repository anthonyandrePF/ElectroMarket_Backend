package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.dto.LoginRequest;
import com.example.ElectroMarket.dto.RegistroRequest;
import com.example.ElectroMarket.exception.BadRequestException;
import com.example.ElectroMarket.model.Usuario;
import com.example.ElectroMarket.model.Cliente;
import com.example.ElectroMarket.model.Rol;
import com.example.ElectroMarket.service.UsuarioService;
import com.example.ElectroMarket.service.ClienteService;
import com.example.ElectroMarket.service.RolService;
import lombok.RequiredArgsConstructor;
import java.util.Arrays;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UsuarioService usuarioService;
    private final ClienteService clienteService;
    private final RolService rolService;
    private final PasswordEncoder passwordEncoder;
    private static final Pattern SOLO_LETRAS_PATTERN = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$");

    // ============================================================
    //                     ENDPOINT DE PRUEBA
    // ============================================================
    @GetMapping("/test")
    public String test() {
        return "✅ Backend funcionando correctamente!";
    }

    // ============================================================
    //              LOGIN UNIFICADO (ADMIN + CLIENTE)
    // ============================================================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {

        String correo = loginRequest.getCorreo();
        String contrasena = loginRequest.getContrasena();

        // ------------------------------------------------------------
        // 1️⃣ Intentar login como ADMIN (tabla USUARIO)
        // ------------------------------------------------------------
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorCorreo(correo);

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();

            // ✅ Verificar que el usuario esté activo
            if (usuario.getActivo() == null || !usuario.getActivo().equals("S")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "❌ Tu cuenta está inactiva. Contacta al administrador."));
            }

            // ✅ Manejar tanto contraseñas encriptadas como en texto plano
            boolean contrasenaValida = false;
            String contrasenaAlmacenada = usuario.getContrasena();
            
            if (contrasenaAlmacenada != null && contrasenaAlmacenada.startsWith("$2a$")) {
                // Contraseña encriptada con BCrypt
                contrasenaValida = passwordEncoder.matches(contrasena, contrasenaAlmacenada);
            } else {
                // Contraseña en texto plano (compatibilidad con datos existentes)
                contrasenaValida = contrasenaAlmacenada != null && contrasenaAlmacenada.equals(contrasena);
            }

            if (!contrasenaValida) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "❌ Contraseña incorrecta"));
            }

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "tipo", "ADMIN",
                            "message", "✅ Login exitoso",
                            "usuario", Map.of(
                                    "id", usuario.getIdUsuario(),
                                    "nombre", usuario.getNombre(),
                                    "correo", usuario.getCorreo(),
                                    "rol", usuario.getRol().getNombre()
                            )
                    )
            );
        }

        // ------------------------------------------------------------
        // 2️⃣ Intentar login como CLIENTE
        // ------------------------------------------------------------
        Optional<Cliente> clienteOpt = clienteService.buscarPorCorreo(correo);

        if (clienteOpt.isPresent()) {
            Cliente cliente = clienteOpt.get();

            // ✅ Verificar que el cliente esté activo
            if (cliente.getActivo() == null || !cliente.getActivo().equals("S")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "❌ Tu cuenta está inactiva. Contacta al administrador."));
            }

            // contraseña SIN encriptar (por ahora)
            if (!cliente.getContrasena().equals(contrasena)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "❌ Contraseña incorrecta"));
            }

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "tipo", "CLIENTE",
                            "message", "✅ Login exitoso",
                            "cliente", Map.of(
                                    "id_cliente", cliente.getIdCliente(),
                                    "nombre", cliente.getNombre(),
                                    "apellido", cliente.getApellido(),
                                    "correo", cliente.getCorreo(),
                                    "direccion", cliente.getDireccion(),
                                    "telefono", cliente.getTelefono(),
                                    "rol", cliente.getRol() != null ? cliente.getRol().getNombre() : "CLIENTE"
                            )
                    )
            );
        }

        // ------------------------------------------------------------
        // 3️⃣ No existe ni como ADMIN ni como CLIENTE
        // ------------------------------------------------------------
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", "❌ Correo no registrado"));
    }

    @GetMapping("/login")
    public ResponseEntity<?> loginGetHandler() {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body("⚠️ Solo se permite POST.");
    }

    // ============================================================
    //                  REGISTRO PARA CLIENTES
    // ============================================================
@PostMapping("/cliente/registro")
public ResponseEntity<?> registroCliente(@Valid @RequestBody RegistroRequest request, BindingResult bindingResult) {
    try {
        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getAllErrors().get(0).getDefaultMessage();
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ " + errorMessage));
        }

        String dni = request.getDni();
        String nombre = request.getNombre();
        String apellido = request.getApellido();
        String correo = request.getCorreo();
        String contrasena = request.getContrasena();
        String direccion = request.getDireccion();
        String telefono = request.getTelefono();

        // ---------------- VALIDACIONES ----------------
        if (nombre == null || nombre.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El nombre es requerido"));
        }
        
        if (!SOLO_LETRAS_PATTERN.matcher(nombre).matches()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El nombre solo puede contener letras y espacios."));
        }

        if (apellido != null && !apellido.isBlank() && !SOLO_LETRAS_PATTERN.matcher(apellido).matches()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El apellido solo puede contener letras y espacios."));
        }

        if (correo == null || correo.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El correo es requerido"));
        }

        if (clienteService.buscarPorCorreo(correo).isPresent() ||
            usuarioService.buscarPorCorreo(correo).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El correo ya está registrado"));
        }

        if (contrasena == null || contrasena.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ La contraseña es requerida"));
        }

        // --- Validación DNI ---
        if (dni == null || dni.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El DNI es requerido"));
        }

        // Validar formato DNI (8 dígitos)
        String dniNormalizado = dni.replaceAll("\\D", "");
        if (!dniNormalizado.matches("^\\d{8}$")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El DNI debe tener exactamente 8 dígitos"));
        }

        // Verificar si el DNI ya está registrado
        if (clienteService.buscarPorDni(dniNormalizado).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El DNI ya está registrado por otro cliente"));
        }

        // --- Validación dirección ---
        if (direccion == null || direccion.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ La dirección es requerida"));
        }

        if (direccion.length() < 5) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ La dirección debe tener al menos 5 caracteres"));
        }

        // --- Validación teléfono: debe empezar con 9 y tener exactamente 9 dígitos ---
        if (telefono == null || telefono.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El teléfono es requerido"));
        }

        if (!telefono.matches("\\d+")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El teléfono solo debe contener números."));
        }

        if (telefono.length() != 9) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El teléfono debe tener exactamente 9 dígitos."));
        }

        if (!telefono.startsWith("9")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El teléfono debe empezar con 9."));
        }

        // Normalizar teléfono (solo dígitos)
        String telefonoNormalizado = telefono.replaceAll("\\D", "");
        
        // Verificar si el teléfono ya está registrado
        if (clienteService.buscarPorTelefono(telefonoNormalizado).isPresent()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "⚠️ El teléfono ya está registrado por otro cliente"));
        }

                // ---------------- CREAR CLIENTE ----------------
                Cliente cliente = new Cliente();
                cliente.setDni(dniNormalizado);

                // Si el request trae 'apellido' usarlo; sino intentar dividir el campo 'nombre' en nombre/apellido
                String nombreFinal = nombre;
                String apellidoFinal = apellido;
                if ((apellidoFinal == null || apellidoFinal.isBlank()) && nombre != null && nombre.trim().contains(" ")) {
                        String[] parts = nombre.trim().split("\\s+");
                        if (parts.length >= 2) {
                                apellidoFinal = parts[parts.length - 1];
                                nombreFinal = String.join(" ", Arrays.copyOf(parts, parts.length - 1));
                        }
                }

                cliente.setNombre(nombreFinal);
                cliente.setApellido(apellidoFinal != null ? apellidoFinal : "");
        cliente.setCorreo(correo);
        cliente.setDireccion(direccion);
        cliente.setTelefono(telefonoNormalizado);
        cliente.setContrasena(contrasena);
        cliente.setActivo("S"); // ✅ Establecer activo por defecto

        Rol rolCliente = rolService.buscarPorId(2L)
                .orElseThrow(() -> new RuntimeException("❌ Rol CLIENTE no encontrado"));
        cliente.setRol(rolCliente);

        Cliente clienteCreado = clienteService.guardar(cliente);

        return ResponseEntity.ok(
                Map.of(
                        "success", true,
                        "message", "✅ Cliente registrado exitosamente",
                        "cliente", Map.of(
                                "id_cliente", clienteCreado.getIdCliente(),
                                "nombre", clienteCreado.getNombre(),
                                "apellido", clienteCreado.getApellido(),
                                "correo", clienteCreado.getCorreo()
                        )
                )
        );

    } catch (BadRequestException e) {
        // BadRequestException será manejada por GlobalExceptionHandler
        throw e;
    } catch (org.springframework.dao.DataIntegrityViolationException e) {
        // Si aún así ocurre un error de integridad (por ejemplo, race condition), mostrar mensaje claro
        String errorMessage = e.getMessage();
        String userMessage = "Error al registrar cliente";
        
        if (errorMessage != null) {
            if (errorMessage.contains("unique constraint") || errorMessage.contains("ORA-00001")) {
                if (errorMessage.toLowerCase().contains("dni") || errorMessage.contains("SYS_C008383")) {
                    userMessage = "⚠️ El DNI ya está registrado por otro cliente";
                } else if (errorMessage.toLowerCase().contains("correo") || errorMessage.toLowerCase().contains("email")) {
                    userMessage = "⚠️ El correo ya está registrado";
                } else if (errorMessage.toLowerCase().contains("telefono")) {
                    userMessage = "⚠️ El teléfono ya está registrado por otro cliente";
                } else {
                    userMessage = "⚠️ Ya existe un cliente con estos datos únicos (DNI, correo o teléfono)";
                }
            }
        }
        
        return ResponseEntity.badRequest()
                .body(Map.of("success", false, "message", userMessage));
    } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", "⚠️ Error interno: " + e.getMessage()));
    }
}

    // ============================================================
    //        RECUPERAR CONTRASEÑA (OLVIDE CONTRASEÑA)
    // ============================================================
    @PostMapping("/recuperar-contrasena")
    public ResponseEntity<?> recuperarContrasena(@RequestBody Map<String, String> request) {
        try {
            String correo = request.get("correo");

            // Validar que el correo existe
            Optional<Cliente> clienteOpt = clienteService.buscarPorCorreo(correo);
            if (clienteOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "⚠️ El correo no está registrado"));
            }

            // En un sistema real, aquí se enviaría un código por email
            // Para esta versión de prueba, generamos un código aleatorio
            String codigoVerificacion = String.format("%03d", (int)(Math.random() * 1000));

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "message", "✅ Se envió un código al correo: " + correo,
                            "correo", correo,
                            "codigoEnviado", codigoVerificacion  // En producción no se devuelve
                    )
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "⚠️ Error: " + e.getMessage()));
        }
    }

    // ============================================================
    //        VERIFICAR CÓDIGO Y CAMBIAR CONTRASEÑA
    // ============================================================
    @PostMapping("/cambiar-contrasena")
    public ResponseEntity<?> cambiarContrasena(@RequestBody Map<String, String> request) {
        try {
            String correo = request.get("correo");
            String codigo = request.get("codigo");
            String nuevaContrasena = request.get("nuevaContrasena");

            // Validar campos
            if (correo == null || correo.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ El correo es requerido"));
            }

            if (codigo == null || codigo.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ El código es requerido"));
            }

            if (nuevaContrasena == null || nuevaContrasena.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ La nueva contraseña es requerida"));
            }

            // Validar que el código tenga exactamente 3 dígitos
            if (!codigo.matches("^\\d{3}$")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ El código debe ser de 3 dígitos"));
            }

            // Buscar cliente por correo
            Optional<Cliente> clienteOpt = clienteService.buscarPorCorreo(correo);
            if (clienteOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "⚠️ El correo no está registrado"));
            }

            // En un sistema real, validaríamos el código
            // Para esta versión de prueba, aceptamos cualquier código de 3 dígitos
            Cliente cliente = clienteOpt.get();
            cliente.setContrasena(nuevaContrasena);
            clienteService.actualizar(cliente.getIdCliente(), cliente);

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "message", "✅ Contraseña actualizada exitosamente"
                    )
            );
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "⚠️ Error: " + e.getMessage()));
        }
    }

}
