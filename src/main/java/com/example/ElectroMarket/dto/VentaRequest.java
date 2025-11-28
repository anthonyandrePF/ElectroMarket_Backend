package com.example.ElectroMarket.dto;

import lombok.Data;
import java.util.List;

@Data
public class VentaRequest {
    private Long idCliente;
    private List<DetalleVentaRequest> detalles;
    
    @Data
    public static class DetalleVentaRequest {
        private Long idProducto;
        private Integer cantidad;
        private Double precioUnitario;
    }
}