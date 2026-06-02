package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import usco.edu.co.Proyecto.Final.dto.ComentarioRequest;
import usco.edu.co.Proyecto.Final.service.ComentarioService;

/**
 * Expone las operaciones para consultar y publicar comentarios sobre productos.
 */
@RestController
@RequestMapping("/api/comentarios")
@Tag(name = "Comentarios", description = "Resenas y calificaciones de productos")
public class ComentarioController {

    private final ComentarioService comentarioService;

    /**
     * Inicializa ComentarioController con las dependencias necesarias para su funcionamiento.
     */
    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    /**
     * Obtiene los comentarios publicados para un producto, ordenados desde el mas reciente.
     */
    @GetMapping("/producto/{productoId}")
    @Operation(summary = "Listar comentarios por producto", description = "Retorna resenas y calificaciones visibles para un producto.")
    public ResponseEntity<?> listarPorProducto(@PathVariable Long productoId) {
        return ResponseEntity.ok(comentarioService.listarPorProducto(productoId));
    }

    /**
     * Valida los datos recibidos y crea un nuevo registro relacionado con los comentarios de productos.
     */
    @PostMapping
    @Operation(summary = "Crear comentario", description = "Permite comentar y calificar un producto comprado.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> crear(@Valid @RequestBody ComentarioRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comentarioService.crear(request, authentication));
    }
}
