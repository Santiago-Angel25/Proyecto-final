package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import usco.edu.co.Proyecto.Final.service.WishlistService;

/**
 * Expone las operaciones para gestionar la lista de deseos del usuario.
 */
@RestController
@RequestMapping("/api/wishlist")
@Tag(name = "Wishlist", description = "Lista de deseos del usuario autenticado")
@SecurityRequirement(name = "sessionAuth")
public class WishlistController {

    private final WishlistService wishlistService;

    /**
     * Inicializa WishlistController con las dependencias necesarias para su funcionamiento.
     */
    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    /**
     * Obtiene la lista de deseos del usuario autenticado y lo crea si todavia no existe.
     */
    @GetMapping
    @Operation(summary = "Ver wishlist", description = "Retorna los productos guardados en la lista de deseos.")
    public ResponseEntity<?> ver(Authentication authentication) {
        return ResponseEntity.ok(wishlistService.ver(authentication));
    }

    /**
     * Agrega el elemento solicitado a la lista de deseos del usuario autenticado.
     */
    @PostMapping("/productos/{productoId}")
    @Operation(summary = "Agregar producto a wishlist", description = "Guarda un producto en la lista de deseos del usuario autenticado.")
    public ResponseEntity<?> agregar(@PathVariable Long productoId, Authentication authentication) {
        return ResponseEntity.ok(wishlistService.agregar(productoId, authentication));
    }

    /**
     * Elimina el elemento solicitado de la lista de deseos del usuario autenticado.
     */
    @DeleteMapping("/productos/{productoId}")
    @Operation(summary = "Quitar producto de wishlist", description = "Elimina un producto de la lista de deseos.")
    public ResponseEntity<?> quitar(@PathVariable Long productoId, Authentication authentication) {
        return ResponseEntity.ok(wishlistService.quitar(productoId, authentication));
    }
}
