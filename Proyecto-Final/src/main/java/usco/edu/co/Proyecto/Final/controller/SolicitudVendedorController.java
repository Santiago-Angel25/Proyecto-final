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
import usco.edu.co.Proyecto.Final.dto.RechazarSolicitudRequest;
import usco.edu.co.Proyecto.Final.dto.SolicitudVendedorRequest;
import usco.edu.co.Proyecto.Final.service.SolicitudVendedorService;

/**
 * Expone las operaciones para crear, aprobar y rechazar solicitudes de vendedor.
 */
@RestController
@RequestMapping("/api/solicitudes-vendedor")
@Tag(name = "Solicitudes de vendedor", description = "Solicitud, aprobacion y rechazo de vendedores")
public class SolicitudVendedorController {

    private final SolicitudVendedorService solicitudVendedorService;

    /**
     * Inicializa SolicitudVendedorController con las dependencias necesarias para su funcionamiento.
     */
    public SolicitudVendedorController(SolicitudVendedorService solicitudVendedorService) {
        this.solicitudVendedorService = solicitudVendedorService;
    }

    /**
     * Obtiene los registros disponibles de las solicitudes de vendedor.
     */
    @GetMapping
    @Operation(summary = "Listar solicitudes", description = "Endpoint de administrador")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(solicitudVendedorService.listar());
    }

    /**
     * Valida los datos recibidos y crea un nuevo registro relacionado con las solicitudes de vendedor.
     */
    @PostMapping
    @Operation(summary = "Crear solicitud de vendedor", description = "Registra una solicitud para convertir el usuario autenticado en vendedor.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> crear(@Valid @RequestBody SolicitudVendedorRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(solicitudVendedorService.crear(request, authentication));
    }

    /**
     * Aprueba una solicitud de vendedor y asigna el rol correspondiente al usuario.
     */
    @PatchMapping("/{id}/aprobar")
    @Operation(summary = "Aprobar solicitud", description = "Cambia el rol del usuario a VENDEDOR")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> aprobar(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudVendedorService.aprobar(id));
    }

    /**
     * Rechaza una solicitud de vendedor y guarda la observacion administrativa.
     */
    @PatchMapping("/{id}/rechazar")
    @Operation(summary = "Rechazar solicitud")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> rechazar(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) RechazarSolicitudRequest request
    ) {
        return ResponseEntity.ok(solicitudVendedorService.rechazar(id, request));
    }
}
