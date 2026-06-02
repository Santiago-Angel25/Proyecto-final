package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import usco.edu.co.Proyecto.Final.service.SiteFooterService;

/**
 * Expone la configuracion publica del footer del sitio.
 */
@RestController
@RequestMapping("/api/site")
@Tag(name = "Sitio publico", description = "Configuracion publica del sitio")
public class SiteController {
    private final SiteFooterService siteFooterService;

    /**
     * Inicializa SiteController con las dependencias necesarias para su funcionamiento.
     */
    public SiteController(SiteFooterService siteFooterService) {
        this.siteFooterService = siteFooterService;
    }

    /**
     * Obtiene la informacion relacionada con Site almacenado actualmente.
     */
    @GetMapping("/footer")
    @Operation(summary = "Obtener footer publico", description = "Retorna la configuracion activa del footer para el sitio.")
    public ResponseEntity<?> footer() {
        return ResponseEntity.ok(siteFooterService.obtener());
    }
}
