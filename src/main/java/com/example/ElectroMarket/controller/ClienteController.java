package com.example.ElectroMarket.controller;

import com.example.ElectroMarket.exception.BadRequestException;
import com.example.ElectroMarket.model.Cliente;
import com.example.ElectroMarket.model.Producto;
import com.example.ElectroMarket.model.Venta;
import com.example.ElectroMarket.model.DetalleVenta;
import com.example.ElectroMarket.dto.VentaRequest;
import com.example.ElectroMarket.service.ClienteService;
import com.example.ElectroMarket.service.UsuarioService;
import com.example.ElectroMarket.service.ProductoService;
import com.example.ElectroMarket.service.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ClienteController {

    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final VentaService ventaService;
    private static final Pattern SOLO_LETRAS_PATTERN = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$");

    // ---------------------------------------------------------
    // CLIENTE
    // ---------------------------------------------------------

    @GetMapping
    public ResponseEntity<List<Cliente>> listar() {
        return ResponseEntity.ok(clienteService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> obtener(@PathVariable Long id) {
        return clienteService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Cliente> crear(@RequestBody Cliente cliente) {
        return ResponseEntity.ok(clienteService.guardar(cliente));
    }

        @PutMapping("/{id}")
        public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Map<String, Object> clienteMap) {
                try {
                        // Construir entidad Cliente a partir del mapa (tolerante a diferentes Content-Type)
                        Cliente cliente = clienteService.buscarPorId(id).orElse(new Cliente());

                        if (clienteMap.containsKey("nombre")) {
                                String nombre = getStringValue(clienteMap.get("nombre"));
                                if (nombre == null || nombre.isBlank()) {
                                        return ResponseEntity.badRequest()
                                                .body(Map.of("success", false, "message", "El nombre no puede estar vacío"));
                                }
                                if (!SOLO_LETRAS_PATTERN.matcher(nombre).matches()) {
                                        return ResponseEntity.badRequest()
                                                .body(Map.of("success", false, "message", "El nombre solo puede contener letras y espacios"));
                                }
                                cliente.setNombre(nombre);
                        }

                        if (clienteMap.containsKey("apellido")) {
                                String apellido = getStringValue(clienteMap.get("apellido"));
                                if (apellido != null && !apellido.isBlank()) {
                                        if (!SOLO_LETRAS_PATTERN.matcher(apellido).matches()) {
                                                return ResponseEntity.badRequest()
                                                        .body(Map.of("success", false, "message", "El apellido solo puede contener letras y espacios"));
                                        }
                                        cliente.setApellido(apellido);
                                }
                        }

                        if (clienteMap.containsKey("correo")) {
                                String correo = getStringValue(clienteMap.get("correo"));
                                if (correo != null && !correo.isBlank()) {
                                        // Validar formato básico de correo
                                        if (!correo.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                                                return ResponseEntity.badRequest()
                                                        .body(Map.of("success", false, "message", "El formato del correo electrónico no es válido"));
                                        }
                                        // Verificar que el correo no esté en uso por otro cliente o usuario
                                        if (!correo.equalsIgnoreCase(cliente.getCorreo())) {
                                                if (clienteService.buscarPorCorreo(correo).isPresent()) {
                                                        return ResponseEntity.badRequest()
                                                                .body(Map.of("success", false, "message", "⚠️ El correo ya está registrado por otro cliente"));
                                                }
                                                // Verificar también en usuarios
                                                if (usuarioService.buscarPorCorreo(correo).isPresent()) {
                                                        return ResponseEntity.badRequest()
                                                                .body(Map.of("success", false, "message", "⚠️ El correo ya está registrado por un usuario administrador"));
                                                }
                                        }
                                        cliente.setCorreo(correo);
                                }
                        }
                        if (clienteMap.containsKey("direccion")) cliente.setDireccion((String) clienteMap.get("direccion"));
                        if (clienteMap.containsKey("telefono")) {
                                String telefono = getStringValue(clienteMap.get("telefono"));
                                if (telefono != null && !telefono.isBlank()) {
                                        // Normalizar teléfono (solo dígitos)
                                        String telefonoNormalizado = telefono.replaceAll("\\D", "");
                                        // Verificar que el teléfono no esté en uso por otro cliente
                                        if (!telefonoNormalizado.equals(cliente.getTelefono())) {
                                                if (clienteService.buscarPorTelefono(telefonoNormalizado).isPresent()) {
                                                        return ResponseEntity.badRequest()
                                                                .body(Map.of("success", false, "message", "⚠️ El teléfono ya está registrado por otro cliente"));
                                                }
                                        }
                                        cliente.setTelefono(telefonoNormalizado);
                                }
                        }
                        // ✅ DNI no se puede modificar - ignorar si viene en el request
                        // Si intentan modificar el DNI, validar que no esté duplicado (aunque no se permita cambiar)
                        if (clienteMap.containsKey("dni")) {
                                String dni = getStringValue(clienteMap.get("dni"));
                                if (dni != null && !dni.isBlank()) {
                                        String dniNormalizado = dni.replaceAll("\\D", "");
                                        // Verificar que el DNI no esté en uso por otro cliente (solo si es diferente al actual)
                                        if (!dniNormalizado.equals(cliente.getDni())) {
                                                if (clienteService.buscarPorDni(dniNormalizado).isPresent()) {
                                                        return ResponseEntity.badRequest()
                                                                .body(Map.of("success", false, "message", "⚠️ El DNI ya está registrado por otro cliente"));
                                                }
                                        }
                                }
                        }

                        // Estado/activo (guardar 'S'/'N')
                        if (clienteMap.containsKey("activo")) {
                                Object a = clienteMap.get("activo");
                                if (a != null) cliente.setActivo(a.toString());
                        }

                        // ✅ Rol NO se puede modificar desde la edición de cliente - ignorar si viene en el request
                        // if (clienteMap.containsKey("rol")) { ... }

                        Cliente actualizado = clienteService.actualizar(id, cliente);
                        return ResponseEntity.ok(actualizado);
                } catch (BadRequestException e) {
                        // BadRequestException será manejada por GlobalExceptionHandler
                        throw e;
                } catch (Exception e) {
                        e.printStackTrace();
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                        .body(Map.of("success", false, "message", "Error al actualizar cliente: " + e.getMessage()));
                }
        }

        private String getStringValue(Object value) {
                if (value == null) {
                        return null;
                }
                String str = value.toString().trim();
                return str.isEmpty() ? "" : str;
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<?> eliminar(@PathVariable Long id) {
                // Evitar excepción por restricción referencial: comprobar ventas relacionadas
                List<Venta> ventas = ventaService.listarPorCliente(id);
                if (ventas != null && !ventas.isEmpty()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                        .body(Map.of("success", false, "message", "No se puede eliminar el cliente: existen ventas relacionadas."));
                }

                clienteService.eliminar(id);
                return ResponseEntity.noContent().build();
        }

    @GetMapping("/buscar")
    public ResponseEntity<Cliente> buscarPorCorreo(@RequestParam String correo) {
        return clienteService.buscarPorCorreo(correo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar-telefono")
    public ResponseEntity<Cliente> buscarPorTelefono(@RequestParam String telefono) {
        return clienteService.buscarPorTelefono(telefono)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ============================================================
    //        CAMBIAR CONTRASEÑA DESDE CONFIGURACIÓN DE CUENTA
    // ============================================================
    @PostMapping("/{id}/cambiar-contrasena")
    public ResponseEntity<?> cambiarContrasena(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String contrasenaActual = request.get("contrasenaActual");
            String nuevaContrasena = request.get("nuevaContrasena");
            String confirmarContrasena = request.get("confirmarContrasena");

            // Validar campos
            if (contrasenaActual == null || contrasenaActual.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ La contraseña actual es requerida"));
            }

            if (nuevaContrasena == null || nuevaContrasena.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ La nueva contraseña es requerida"));
            }

            if (confirmarContrasena == null || confirmarContrasena.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ Debe confirmar la nueva contraseña"));
            }

            // Validar que la nueva contraseña tenga al menos 6 caracteres
            if (nuevaContrasena.length() < 6) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ La nueva contraseña debe tener al menos 6 caracteres"));
            }

            // Validar que las contraseñas nuevas coincidan
            if (!nuevaContrasena.equals(confirmarContrasena)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ Las contraseñas nuevas no coinciden"));
            }

            // Validar que la nueva contraseña sea diferente a la actual
            if (contrasenaActual.equals(nuevaContrasena)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "⚠️ La nueva contraseña debe ser diferente a la actual"));
            }

            // Buscar cliente
            Cliente cliente = clienteService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

            // Validar contraseña actual
            if (!cliente.getContrasena().equals(contrasenaActual)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "⚠️ La contraseña actual es incorrecta"));
            }

            // Actualizar contraseña
            cliente.setContrasena(nuevaContrasena);
            clienteService.actualizar(id, cliente);

            return ResponseEntity.ok(
                    Map.of(
                            "success", true,
                            "message", "✅ Contraseña actualizada exitosamente"
                    )
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "⚠️ " + e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "⚠️ Error: " + e.getMessage()));
        }
    }

    // ---------------------------------------------------------
    // PRODUCTOS
    // ---------------------------------------------------------

    @GetMapping("/productos")
    public ResponseEntity<?> obtenerProductos() {
        try {
            List<Producto> productos = productoService.listar();

            List<Map<String, Object>> productosResponse = productos.stream()
                    .map(producto -> {
                        Map<String, Object> productoMap = new HashMap<>();
                        productoMap.put("id_producto", producto.getIdProducto());
                        productoMap.put("nombre", producto.getNombre());
                        productoMap.put("descripcion", producto.getDescripcion());
                        productoMap.put("precio", producto.getPrecio());
                        productoMap.put("stock", producto.getStock());
                        productoMap.put("categoria", producto.getCategoria() != null ?
                                producto.getCategoria().getNombre() : "Sin categoría");
                        productoMap.put("marca", producto.getMarca());

                        String imagenUrl = "https://via.placeholder.com/300x200/667eea/white?text=" +
                                producto.getNombre().replace(" ", "+");

                        if (producto.getImagenes() != null && !producto.getImagenes().isEmpty()) {
                            imagenUrl = producto.getImagenes().get(0).getUrlImagen();
                        }

                        productoMap.put("imagen_url", imagenUrl);
                        return productoMap;
                    })
                    .collect(Collectors.toList());

            List<String> categorias = productos.stream()
                    .map(producto -> producto.getCategoria() != null ?
                            producto.getCategoria().getNombre() : "Sin categoría")
                    .distinct()
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("productos", productosResponse);
            response.put("categorias", categorias);
            response.put("total_productos", productos.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al obtener productos: " + e.getMessage()));
        }
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<?> obtenerProducto(@PathVariable Long id) {
        try {
            Producto producto = productoService.buscarPorId(id)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            Map<String, Object> productoMap = new HashMap<>();
            productoMap.put("id_producto", producto.getIdProducto());
            productoMap.put("nombre", producto.getNombre());
            productoMap.put("descripcion", producto.getDescripcion());
            productoMap.put("precio", producto.getPrecio());
            productoMap.put("stock", producto.getStock());
            productoMap.put("categoria", producto.getCategoria() != null ?
                    producto.getCategoria().getNombre() : "Sin categoría");
            productoMap.put("marca", producto.getMarca() != null ?
                    producto.getMarca() : "Sin marca");

            List<String> imagenes = producto.getImagenes().stream()
                    .map(imagen -> imagen.getUrlImagen())
                    .collect(Collectors.toList());
            productoMap.put("imagenes", imagenes);

            return ResponseEntity.ok(Map.of("success", true, "producto", productoMap));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Producto no encontrado"));
        }
    }

    // ---------------------------------------------------------
    // REALIZAR COMPRA
    // ---------------------------------------------------------

    @PostMapping("/comprar")
    public ResponseEntity<?> realizarCompra(@RequestBody VentaRequest ventaRequest) {
        try {
            Cliente cliente = clienteService.buscarPorId(ventaRequest.getIdCliente())
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

            Venta venta = new Venta();
            venta.setCliente(cliente);
            venta.setEstado("Pendiente");

            List<DetalleVenta> detalles = ventaRequest.getDetalles().stream()
                    .map(detalleRequest -> {
                        Producto producto = productoService.buscarPorId(detalleRequest.getIdProducto())
                                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + detalleRequest.getIdProducto()));

                        if (producto.getStock() < detalleRequest.getCantidad()) {
                            throw new RuntimeException("Stock insuficiente para: " + producto.getNombre() +
                                    ". Disponible: " + producto.getStock() + ", Solicitado: " + detalleRequest.getCantidad());
                        }

                        // actualizar stock
                        producto.setStock(producto.getStock() - detalleRequest.getCantidad());
                        productoService.guardar(producto);

                        // crear detalle fijo-histórico
                        DetalleVenta detalle = new DetalleVenta();
                        detalle.setProducto(producto);
                        detalle.setCantidad(detalleRequest.getCantidad());
                        detalle.setPrecioUnitario(BigDecimal.valueOf(detalleRequest.getPrecioUnitario()));

                        detalle.setVenta(venta);

                        return detalle;
                    }).collect(Collectors.toList());

            venta.setDetalles(detalles);

            Venta ventaGuardada = ventaService.guardar(venta);

            BigDecimal total = ventaGuardada.getDetalles().stream()
                    .map(det -> det.getPrecioUnitario().multiply(BigDecimal.valueOf(det.getCantidad())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Construir detalles completos de la venta para respuesta
            List<Map<String, Object>> detallesResponse = ventaGuardada.getDetalles().stream()
                    .map(det -> {
                        Map<String, Object> d = new HashMap<>();
                        d.put("id_detalle", det.getIdDetalleVenta());
                        d.put("nombre", det.getProducto() != null ? det.getProducto().getNombre() : "Producto eliminado");
                        d.put("cantidad", det.getCantidad());
                        d.put("precio_unitario", det.getPrecioUnitario().doubleValue());
                        d.put("subtotal", det.getPrecioUnitario().multiply(BigDecimal.valueOf(det.getCantidad())).doubleValue());
                        
                        String imagenUrl = "https://via.placeholder.com/300x200/667eea/white?text=Imagen+No+Disponible";
                        if (det.getProducto() != null && det.getProducto().getImagenes() != null 
                                && !det.getProducto().getImagenes().isEmpty()) {
                            imagenUrl = det.getProducto().getImagenes().get(0).getUrlImagen();
                        }
                        d.put("imagen_url", imagenUrl);
                        return d;
                    }).collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Compra realizada exitosamente");
            response.put("venta", Map.of(
                    "id_venta", ventaGuardada.getIdVenta(),
                    "fecha", ventaGuardada.getFecha(),
                    "estado", ventaGuardada.getEstado() != null ? ventaGuardada.getEstado() : "Pendiente",
                    "total", total.doubleValue(),
                    "cliente", Map.of(
                            "id_cliente", cliente.getIdCliente(),
                            "nombre", cliente.getNombre(),
                            "apellido", cliente.getApellido(),
                            "correo", cliente.getCorreo(),
                            "telefono", cliente.getTelefono(),
                            "direccion", cliente.getDireccion(),
                            "dni", cliente.getDni()
                    ),
                    "detalles", detallesResponse
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Error al realizar compra: " + e.getMessage()));
        }
    }

    // ---------------------------------------------------------
    // HISTORIAL DE COMPRAS (con productos eliminados)
    // ---------------------------------------------------------

    @GetMapping("/{clienteId}/compras")
    public ResponseEntity<?> obtenerComprasCliente(@PathVariable Long clienteId) {
        try {
            Cliente cliente = clienteService.buscarPorId(clienteId)
                    .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

            List<Venta> ventas = ventaService.listarPorClienteConDetalles(clienteId);

            List<Map<String, Object>> comprasResponse = ventas.stream()
                    .map(venta -> {
                        Map<String, Object> ventaMap = new HashMap<>();
                        ventaMap.put("id_venta", venta.getIdVenta());
                        ventaMap.put("fecha", venta.getFecha());
                        // Usar el estado real de la venta en lugar de hardcodear "Completado"
                        ventaMap.put("estado", venta.getEstado() != null ? venta.getEstado() : "Completado");

                        List<Map<String, Object>> detalles = (venta.getDetalles() == null)
                                ? List.of()
                                : venta.getDetalles().stream()
                                        .map(det -> {
                                            Map<String, Object> d = new HashMap<>();

                                            d.put("id_producto",
                                                    det.getProducto() != null ?
                                                            det.getProducto().getIdProducto() : null);

                                            // nombre del producto directamente
                                            String nombre = det.getProducto() != null ?
                                                    det.getProducto().getNombre() : "Producto eliminado";
                                            d.put("nombre", nombre);

                                            BigDecimal pu = det.getPrecioUnitario();
                                            if (pu == null) pu = BigDecimal.ZERO;

                                            d.put("precio_unitario", pu);
                                            d.put("cantidad", det.getCantidad());

                                            BigDecimal subtotal = pu.multiply(BigDecimal.valueOf(
                                                    det.getCantidad() != null ? det.getCantidad() : 0));

                                            d.put("subtotal", subtotal);

                                            // Obtener imagen del producto
                                            String imagenUrl = "https://via.placeholder.com/300x200/667eea/white?text=Imagen+No+Disponible";
                                            if (det.getProducto() != null && det.getProducto().getImagenes() != null 
                                                    && !det.getProducto().getImagenes().isEmpty()) {
                                                imagenUrl = det.getProducto().getImagenes().get(0).getUrlImagen();
                                            }
                                            d.put("imagen_url", imagenUrl);

                                            return d;
                                        }).collect(Collectors.toList());

                        BigDecimal total = detalles.stream()
                                .map(d -> (BigDecimal) d.get("subtotal"))
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                        ventaMap.put("total", total);
                        ventaMap.put("detalles", detalles);
                        
                        // 🔥 AGREGAR DATOS DEL CLIENTE A CADA VENTA
                        ventaMap.put("cliente", Map.of(
                                "id_cliente", cliente.getIdCliente(),
                                "nombre", cliente.getNombre(),
                                "apellido", cliente.getApellido(),
                                "correo", cliente.getCorreo(),
                                "telefono", cliente.getTelefono(),
                                "direccion", cliente.getDireccion(),
                                "dni", cliente.getDni()
                        ));

                        return ventaMap;
                    }).collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "compras", comprasResponse
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al obtener compras: " + e.getMessage()));
        }
    }

}
