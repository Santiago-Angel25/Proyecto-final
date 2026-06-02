package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import usco.edu.co.Proyecto.Final.service.AdminService;

/**
 * Expone los banners activos que se muestran en la pagina principal.
 */
@RestController
@Tag(name = "Contenido visual", description = "Banners publicos del carrusel")
public class BannerCarruselController {

    private final AdminService adminService;

    /**
     * Inicializa BannerCarruselController con las dependencias necesarias para su funcionamiento.
     */
    public BannerCarruselController(AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * Obtiene los banners activos que deben mostrarse en la pagina principal.
     */
    @GetMapping("/api/banners")
    @Operation(summary = "Listar banners activos", description = "Retorna los banners visibles en el inicio.")
    public ResponseEntity<?> listarActivos() {
        return ResponseEntity.ok(adminService.listarBannersActivos());
    }
}
