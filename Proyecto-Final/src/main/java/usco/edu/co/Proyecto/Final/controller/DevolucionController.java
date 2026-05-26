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

@RestController
@RequestMapping("/api/devoluciones")
@Tag(name = "Devoluciones", description = "Solicitudes y gestion de devoluciones")
@SecurityRequirement(name = "sessionAuth")
public class DevolucionController {

    private final DevolucionService devolucionService;

    public DevolucionController(DevolucionService devolucionService) {
        this.devolucionService = devolucionService;
    }

    @PostMapping
    @Operation(summary = "Solicitar devolucion", description = "El comprador solicita devolver un producto de un pedido entregado.")
    public ResponseEntity<?> solicitar(@Valid @RequestBody DevolucionRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(devolucionService.solicitar(request, authentication));
    }

    @GetMapping("/mis-devoluciones")
    @Operation(summary = "Listar mis devoluciones")
    public ResponseEntity<?> misDevoluciones(Authentication authentication) {
        return ResponseEntity.ok(devolucionService.misDevoluciones(authentication));
    }

    @GetMapping("/vendedor")
    @Operation(summary = "Listar devoluciones del vendedor")
    public ResponseEntity<?> devolucionesVendedor(Authentication authentication) {
        return ResponseEntity.ok(devolucionService.devolucionesVendedor(authentication));
    }

    @PatchMapping("/vendedor/{id}/estado")
    @Operation(summary = "Actualizar devolucion como vendedor")
    public ResponseEntity<?> actualizarVendedor(@PathVariable Long id, @Valid @RequestBody EstadoDevolucionRequest request, Authentication authentication) {
        return ResponseEntity.ok(devolucionService.actualizarEstadoVendedor(id, request, authentication));
    }

    @GetMapping("/admin")
    @Operation(summary = "Listar todas las devoluciones")
    public ResponseEntity<?> listarAdmin() {
        return ResponseEntity.ok(devolucionService.listarTodas());
    }

    @PatchMapping("/admin/{id}/estado")
    @Operation(summary = "Actualizar devolucion como administrador")
    public ResponseEntity<?> actualizarAdmin(@PathVariable Long id, @Valid @RequestBody EstadoDevolucionRequest request) {
        return ResponseEntity.ok(devolucionService.actualizarEstadoAdmin(id, request));
    }
}
