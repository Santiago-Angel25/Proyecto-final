package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import usco.edu.co.Proyecto.Final.dto.CarritoItemRequest;
import usco.edu.co.Proyecto.Final.service.CarritoService;

import java.util.Map;

@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Gestion del carrito de compras del usuario autenticado")
@SecurityRequirement(name = "sessionAuth")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    @Operation(summary = "Ver carrito", description = "Retorna el carrito y sus productos para el usuario autenticado.")
    public ResponseEntity<?> ver(Authentication authentication) {
        return ResponseEntity.ok(carritoService.ver(authentication));
    }

    @PostMapping("/items")
    @Operation(summary = "Agregar producto al carrito", description = "Agrega un producto con cantidad y talla opcional.")
    public ResponseEntity<?> agregar(@Valid @RequestBody CarritoItemRequest request, Authentication authentication) {
        return ResponseEntity.ok(carritoService.agregar(request, authentication));
    }

    @PutMapping("/items/{productoId}")
    @Operation(summary = "Actualizar cantidad de producto", description = "Cambia la cantidad de un producto del carrito.")
    public ResponseEntity<?> actualizar(
            @PathVariable Long productoId,
            @Valid @RequestBody CarritoItemRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(carritoService.actualizarCantidad(productoId, request, authentication));
    }

    @DeleteMapping("/items/{productoId}")
    @Operation(summary = "Quitar producto del carrito", description = "Elimina un producto especifico del carrito.")
    public ResponseEntity<?> quitar(@PathVariable Long productoId, Authentication authentication) {
        return ResponseEntity.ok(carritoService.quitar(productoId, authentication));
    }

    @DeleteMapping
    @Operation(summary = "Vaciar carrito", description = "Elimina todos los productos del carrito autenticado.")
    public ResponseEntity<?> vaciar(Authentication authentication) {
        carritoService.vaciar(authentication);
        return ResponseEntity.ok(Map.of("message", "Carrito vaciado"));
    }
}
