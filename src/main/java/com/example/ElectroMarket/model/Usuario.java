package com.example.ElectroMarket.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "usuario", uniqueConstraints = {
        @UniqueConstraint(columnNames = "correo") // 🔒 asegura unicidad a nivel de BD
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ⚠️ Verifica que Oracle use una secuencia o trigger
    @Column(name = "id_usuario") // ✅ coincide con el nombre exacto de tu tabla Oracle
    private Long idUsuario;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "correo", nullable = false, unique = true, length = 100)
    private String correo;

    @Column(name = "contrasena", nullable = false, length = 255) // 🔐 ampliado por longitud del hash BCrypt
    private String contrasena;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol", nullable = false)
    @JsonIgnoreProperties({ "hibernateLazyInitializer", "handler", "usuarios" })
    private Rol rol;

    @Column(nullable = false, columnDefinition = "CHAR(1) DEFAULT 'S'")
    private String activo;
}
