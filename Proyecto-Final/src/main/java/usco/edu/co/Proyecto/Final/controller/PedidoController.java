package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import usco.edu.co.Proyecto.Final.dto.PedidoRequest;
import usco.edu.co.Proyecto.Final.dto.EstadoEnvioRequest;
import usco.edu.co.Proyecto.Final.service.PedidoService;
import usco.edu.co.Proyecto.Final.service.ReporteService;

/**
 * Expone las operaciones para crear pedidos, consultar compras y actualizar envios.
 */
@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Creacion de pedidos, compras del usuario y gestion de envios por vendedor")
@SecurityRequirement(name = "sessionAuth")
public class PedidoController {

    private final PedidoService pedidoService;
    private final ReporteService reporteService;

    /**
     * Inicializa PedidoController con las dependencias necesarias para su funcionamiento.
     */
    public PedidoController(PedidoService pedidoService, ReporteService reporteService) {
        this.pedidoService = pedidoService;
        this.reporteService = reporteService;
    }

    /**
     * Crea un pedido con los productos del carrito, descuenta el inventario y registra el pago.
     */
    @PostMapping
    @Operation(summary = "Crear pedido desde el carrito", description = "Genera un pedido con los productos del carrito autenticado, direccion, metodo de pago y tipo de entrega.")
    public ResponseEntity<?> crearDesdeCarrito(@RequestBody(required = false) PedidoRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crearDesdeCarrito(request, authentication));
    }

    /**
     * Obtiene el historial de pedidos realizados por el usuario autenticado.
     */
    @GetMapping("/mis-pedidos")
    @Operation(summary = "Listar mis pedidos", description = "Retorna el historial de compras y datos de seguimiento del comprador autenticado.")
    public ResponseEntity<?> misPedidos(Authentication authentication) {
        return ResponseEntity.ok(pedidoService.misPedidos(authentication));
    }

    /**
     * Descarga la factura PDF correspondiente al pedido solicitado.
     */
    @GetMapping("/{id}/factura/pdf")
    @Operation(summary = "Descargar factura PDF", description = "Genera la factura del pedido con JasperReports.")
    public ResponseEntity<byte[]> descargarFactura(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=factura-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(reporteService.generarFacturaPedido(id, authentication));
    }

    /**
     * Obtiene los pedidos que contienen productos del vendedor autenticado.
     */
    @GetMapping("/vendedor")
    @Operation(summary = "Listar pedidos del vendedor", description = "Retorna pedidos que contienen productos del vendedor autenticado.")
    public ResponseEntity<?> pedidosVendedor(Authentication authentication) {
        return ResponseEntity.ok(pedidoService.pedidosVendedor(authentication));
    }

    /**
     * Descarga el reporte PDF de ventas del vendedor autenticado.
     */
    @GetMapping("/vendedor/reporte/pdf")
    @Operation(summary = "Descargar reporte PDF del vendedor", description = "Genera un reporte JasperReports con ventas y productos del vendedor autenticado.")
    public ResponseEntity<byte[]> descargarReporteVendedor(Authentication authentication) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte-vendedor-ventas.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(reporteService.generarReporteVendedorPedidos(authentication));
    }

    /**
     * Actualiza el estado de los pedidos verificando que pertenezca al vendedor autenticado.
     */
    @PatchMapping("/vendedor/{id}/estado-envio")
    @Operation(summary = "Actualizar estado de envio como vendedor", description = "Avanza el estado de envio de un pedido propio sin permitir retrocesos.")
    public ResponseEntity<?> actualizarEstadoVendedor(
            @PathVariable Long id,
            @Valid @RequestBody EstadoEnvioRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(pedidoService.actualizarEstadoEnvioVendedor(id, request, authentication));
    }
}
