// package com.example.ElectroMarket.security;

// import com.example.ElectroMarket.model.Usuario;
// import lombok.AllArgsConstructor;
// import org.springframework.security.core.GrantedAuthority;
// import org.springframework.security.core.authority.SimpleGrantedAuthority;
// import org.springframework.security.core.userdetails.UserDetails;

// import java.util.Collection;
// import java.util.List;

// @AllArgsConstructor
// public class CustomUserDetails implements UserDetails {

//     private final Usuario usuario;

//     @Override
//     public Collection<? extends GrantedAuthority> getAuthorities() {
//         return List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre().toUpperCase()));
//     }

//     @Override
//     public String getPassword() {
//         return usuario.getContrasena();
//     }

//     @Override
//     public String getUsername() {
//         return usuario.getCorreo();
//     }

//     @Override
//     public boolean isAccountNonExpired() {
//         return true;
//     }

//     @Override
//     public boolean isAccountNonLocked() {
//         return true;
//     }

//     @Override
//     public boolean isCredentialsNonExpired() {
//         return true;
//     }

//     @Override
//     public boolean isEnabled() {
//         return true;
//     }
// }
