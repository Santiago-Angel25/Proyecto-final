package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import usco.edu.co.Proyecto.Final.service.AdminService;

@RestController
@Tag(name = "Contenido visual", description = "Banners publicos del carrusel")
public class BannerCarruselController {

    private final AdminService adminService;

    public BannerCarruselController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/api/banners")
    @Operation(summary = "Listar banners activos", description = "Retorna los banners visibles en el inicio.")
    public ResponseEntity<?> listarActivos() {
        return ResponseEntity.ok(adminService.listarBannersActivos());
    }
}
