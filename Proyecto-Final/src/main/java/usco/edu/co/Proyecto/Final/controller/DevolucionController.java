package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import usco.edu.co.Proyecto.Final.dto.DevolucionRequest;
import usco.edu.co.Proyecto.Final.dto.EstadoDevolucionRequest;
import usco.edu.co.Proyecto.Final.service.DevolucionService;

/**
 * Expone las operaciones para solicitar y gestionar devoluciones.
 */
@RestController
@RequestMapping("/api/devoluciones")
@Tag(name = "Devoluciones", description = "Solicitudes y gestion de devoluciones")
@SecurityRequirement(name = "sessionAuth")
public class DevolucionController {

    private final DevolucionService devolucionService;

    /**
     * Inicializa DevolucionController con las dependencias necesarias para su funcionamiento.
     */
    public DevolucionController(DevolucionService devolucionService) {
        this.devolucionService = devolucionService;
    }

    /**
     * Registra una solicitud de devolucion para un producto comprado y entregado.
     */
    @PostMapping
    @Operation(summary = "Solicitar devolucion", description = "El comprador solicita devolver un producto de un pedido entregado.")
    public ResponseEntity<?> solicitar(@Valid @RequestBody DevolucionRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(devolucionService.solicitar(request, authentication));
    }

    /**
     * Obtiene las solicitudes de devolucion creadas por el comprador autenticado.
     */
    @GetMapping("/mis-devoluciones")
    @Operation(summary = "Listar mis devoluciones")
    public ResponseEntity<?> misDevoluciones(Authentication authentication) {
        return ResponseEntity.ok(devolucionService.misDevoluciones(authentication));
    }

    /**
     * Obtiene las devoluciones asociadas a productos del vendedor autenticado.
     */
    @GetMapping("/vendedor")
    @Operation(summary = "Listar devoluciones del vendedor")
    public ResponseEntity<?> devolucionesVendedor(Authentication authentication) {
        return ResponseEntity.ok(devolucionService.devolucionesVendedor(authentication));
    }

    /**
     * Actualiza el estado de una devolucion perteneciente al vendedor autenticado.
     */
    @PatchMapping("/vendedor/{id}/estado")
    @Operation(summary = "Actualizar devolucion como vendedor")
    public ResponseEntity<?> actualizarVendedor(@PathVariable Long id, @Valid @RequestBody EstadoDevolucionRequest request, Authentication authentication) {
        return ResponseEntity.ok(devolucionService.actualizarEstadoVendedor(id, request, authentication));
    }

    /**
     * Obtiene todas las solicitudes registradas para la gestion administrativa de las devoluciones.
     */
    @GetMapping("/admin")
    @Operation(summary = "Listar todas las devoluciones")
    public ResponseEntity<?> listarAdmin() {
        return ResponseEntity.ok(devolucionService.listarTodas());
    }

    /**
     * Actualiza el estado de las devoluciones desde el panel administrativo.
     */
    @PatchMapping("/admin/{id}/estado")
    @Operation(summary = "Actualizar devolucion como administrador")
    public ResponseEntity<?> actualizarAdmin(@PathVariable Long id, @Valid @RequestBody EstadoDevolucionRequest request) {
        return ResponseEntity.ok(devolucionService.actualizarEstadoAdmin(id, request));
    }
}
