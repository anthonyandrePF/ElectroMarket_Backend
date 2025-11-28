package com.example.ElectroMarket.service.impl;

import com.example.ElectroMarket.model.Usuario;
import com.example.ElectroMarket.repository.UsuarioRepository;
import com.example.ElectroMarket.service.UsuarioService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
// import org.springframework.security.crypto.password.PasswordEncoder; //
// import jakarta.annotation.PostConstruct; // ✅ Desactivamos por el momento

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    //private final PasswordEncoder passwordEncoder; // ✅ Encriptador de contraseñas

    @Override
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        // ✅ Evita errores por espacios o mayúsculas - búsqueda case-insensitive
        if (correo == null || correo.isBlank()) {
            return Optional.empty();
        }
        return usuarioRepository.findByCorreoIgnoreCase(correo.trim());
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        // ✅ Normaliza el correo antes de guardar
        if (usuario.getCorreo() != null) {
            usuario.setCorreo(usuario.getCorreo().trim().toLowerCase());
        }

        // ✅ Encripta la contraseña si no lo está aún
         //if (usuario.getContrasena() != null && !usuario.getContrasena().startsWith("$2a$")) {
         //    usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
         //}

        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario actualizar(Long id, Usuario usuario) {
        return usuarioRepository.findById(id)
                .map(u -> {
                    u.setNombre(usuario.getNombre());
                    u.setCorreo(usuario.getCorreo());

                    // ✅ Encripta si se modifica la contraseña / por ahora está desactivado
                    if (usuario.getContrasena() != null && !usuario.getContrasena().isBlank()) {
                        // if (!usuario.getContrasena().startsWith("$2a$")) {
                        //     u.setContrasena(passwordEncoder.encode(usuario.getContrasena()));
                        // } else {
                         //    u.setContrasena(usuario.getContrasena());
                       //  }
                       u.setContrasena(usuario.getContrasena());
                    }

                    u.setRol(usuario.getRol());
                    return usuarioRepository.save(u);
                }).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @Override
    public void eliminar(Long id) {
        usuarioRepository.deleteById(id);
    }

    @Override
    public List<Usuario> listarPorRol(String nombreRol) {
        if (nombreRol == null || nombreRol.isBlank()) {
            return List.of();
        }
        return usuarioRepository.findByRolNombreIgnoreCase(nombreRol.trim());
    }

    // ✅ Método temporal para encriptar contraseñas existentes en texto plano// por ahora desactivamos
   // @PostConstruct
    //public void encriptarContrasenasExistentes() {
     //   List<Usuario> usuarios = usuarioRepository.findAll();
     //   for (Usuario u : usuarios) {
     //       String contrasena = u.getContrasena();
     //       if (contrasena != null && !contrasena.startsWith("$2a$")) {
     //           u.setContrasena(passwordEncoder.encode(contrasena));
      //          usuarioRepository.save(u);
     //           System.out.println("🔐 Contraseña encriptada para usuario: " + u.getCorreo());
      //      }
      //  }
   // }
}
