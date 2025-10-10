package com.example.ElectroMarket.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "producto_imagen")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoImagen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idImagen;

    @Column(nullable = false, length = 255)
    private String urlImagen;

    @Column(length = 1)
    private String principal; // 'S' o 'N'

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;
}
