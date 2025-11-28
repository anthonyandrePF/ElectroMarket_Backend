package com.example.ElectroMarket.dto;

import com.example.ElectroMarket.model.DetalleVenta;
import lombok.Data;

@Data
public class DetalleVentaDTO {

    private Long idDetalleVenta;
    private Long idProducto; // puede quedar null
    private String nombreProducto;
    private Integer cantidad;
    private Double precioUnitario;
    private Double subtotal;
    private String imagenProducto;

    public DetalleVentaDTO(DetalleVenta d) {
        this.idDetalleVenta = d.getIdDetalleVenta();

        // Si el producto ya no existe → null sin errores
        this.idProducto = (d.getProducto() != null)
                ? d.getProducto().getIdProducto()
                : null;

        // Datos históricos guardados en la tabla detalle_venta
        this.cantidad = d.getCantidad();
        this.precioUnitario = d.getPrecioUnitario().doubleValue();

        // Nombre del producto si existe (evita nulls cuando el producto fue eliminado)
        if (d.getProducto() != null) {
            this.nombreProducto = d.getProducto().getNombre();
            // Intentar obtener imagen principal si existe
            if (d.getProducto().getImagenes() != null && !d.getProducto().getImagenes().isEmpty()) {
                this.imagenProducto = d.getProducto().getImagenes().get(0).getUrlImagen();
            }
        }

        // Calcular subtotal histórico (precioUnitario * cantidad)
        this.subtotal = this.precioUnitario * (this.cantidad != null ? this.cantidad : 0);
    }
}
