package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import usco.edu.co.Proyecto.Final.service.VendedorPerfilService;

/**
 * Expone la informacion publica de los vendedores registrados.
 */
@RestController
@RequestMapping("/api/vendedores")
@Tag(name = "Vendedores", description = "Perfil publico de tiendas y vendedores")
public class VendedorPerfilController {
    private final VendedorPerfilService vendedorPerfilService;

    /**
     * Inicializa VendedorPerfilController con las dependencias necesarias para su funcionamiento.
     */
    public VendedorPerfilController(VendedorPerfilService vendedorPerfilService) {
        this.vendedorPerfilService = vendedorPerfilService;
    }

    /**
     * Obtiene la informacion publica, los productos y las valoraciones de un vendedor.
     */
    @GetMapping("/{id}/perfil")
    @Operation(summary = "Consultar perfil publico del vendedor", description = "Retorna datos de tienda, productos vendidos y resenas del vendedor.")
    public ResponseEntity<?> perfil(@PathVariable Long id) {
        return ResponseEntity.ok(vendedorPerfilService.perfil(id));
    }
}
