package com.example.ElectroMarket.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "venta")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVenta;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    @JsonIgnoreProperties({"ventas", "hibernateLazyInitializer", "handler"})
    private Cliente cliente;

    // Eliminada la relación con Usuario
    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "id_usuario")
    // @JsonIgnoreProperties({"contrasena", "hibernateLazyInitializer", "handler"})
    // private Usuario usuario;


    // Relación con los detalles
    @OneToMany(
            mappedBy = "venta",
            cascade = CascadeType.ALL,
            orphanRemoval = false,
            fetch = FetchType.LAZY
    )
    @JsonIgnoreProperties({"venta", "hibernateLazyInitializer", "handler"})
    @Builder.Default
    private List<DetalleVenta> detalles = new ArrayList<>();

    @Column(nullable = false, length = 20)
    private String estado;

    // Campo calculado a nivel de entidad para exponer el total en las respuestas JSON
    @Transient
    public java.math.BigDecimal getTotal() {
        if (this.detalles == null || this.detalles.isEmpty()) {
            return java.math.BigDecimal.ZERO;
        }
        return this.detalles.stream()
                .map(d -> {
                    java.math.BigDecimal precio = d.getPrecioUnitario() != null ? d.getPrecioUnitario() : java.math.BigDecimal.ZERO;
                    int cantidad = d.getCantidad() != null ? d.getCantidad() : 0;
                    return precio.multiply(java.math.BigDecimal.valueOf(cantidad));
                })
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }
}
