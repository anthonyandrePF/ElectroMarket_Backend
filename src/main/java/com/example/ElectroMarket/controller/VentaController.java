package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.dto.DetalleVentaDTO;
import com.example.ElectroMarket.dto.VentaRequest;
import com.example.ElectroMarket.model.Venta;
import com.example.ElectroMarket.service.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class VentaController {

    private final VentaService ventaService;

    // Listar ventas
    @GetMapping
    public ResponseEntity<List<Venta>> listar() {
        return ResponseEntity.ok(ventaService.listar());
    }

    // Obtener venta con detalles
    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id) {

        return ventaService.buscarPorIdConDetalles(id).map(venta -> {

            // Convertir detalles a DTO
            List<DetalleVentaDTO> detallesDTO = venta.getDetalles()
                    .stream()
                    .map(DetalleVentaDTO::new)
                    .toList();

            // Cliente DTO
            Map<String, Object> clienteDTO = null;
            if (venta.getCliente() != null) {
                clienteDTO = new HashMap<>();
                clienteDTO.put("idCliente", venta.getCliente().getIdCliente());
                clienteDTO.put("nombre", venta.getCliente().getNombre());
                clienteDTO.put("correo", venta.getCliente().getCorreo());
                clienteDTO.put("telefono", venta.getCliente().getTelefono());
            }

            // Usuario DTO

            // Respuesta
            Map<String, Object> response = new HashMap<>();
            response.put("idVenta", venta.getIdVenta());
            response.put("fecha", venta.getFecha());
            response.put("estado", venta.getEstado());
            response.put("cliente", clienteDTO);
            response.put("detalles", detallesDTO);

            return ResponseEntity.ok(response);

        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Venta> crear(@RequestBody Venta venta) {
        return ResponseEntity.ok(ventaService.guardar(venta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Venta> actualizar(@PathVariable Long id, @RequestBody Venta venta) {
        return ResponseEntity.ok(ventaService.actualizar(id, venta));
    }

    // Actualizar solo el estado de una venta
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String nuevoEstado = body.get("estado");
            if (nuevoEstado == null || nuevoEstado.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "El estado es requerido"));
            }

            Venta venta = ventaService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
            
            venta.setEstado(nuevoEstado);
            Venta ventaActualizada = ventaService.guardar(venta);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Estado actualizado correctamente",
                    "venta", ventaActualizada
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al actualizar estado: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ventaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody VentaRequest request) {
        try {
            Venta venta = ventaService.registrarVenta(request);

            List<DetalleVentaDTO> detallesDTO = venta.getDetalles()
                    .stream()
                    .map(DetalleVentaDTO::new)
                    .toList();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("ventaId", venta.getIdVenta());
            response.put("estado", venta.getEstado());
            response.put("detalles", detallesDTO);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
