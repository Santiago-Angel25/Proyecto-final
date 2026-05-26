package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import usco.edu.co.Proyecto.Final.dto.ProductoRequest;
import usco.edu.co.Proyecto.Final.service.FileUploadService;
import usco.edu.co.Proyecto.Final.service.ProductoService;

import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catalogo publico y CRUD de productos para vendedores")
public class ProductoController {

    private final ProductoService productoService;
    private final FileUploadService fileUploadService;

    public ProductoController(ProductoService productoService, FileUploadService fileUploadService) {
        this.productoService = productoService;
        this.fileUploadService = fileUploadService;
    }

    @GetMapping
    @Operation(summary = "Listar catalogo publico", description = "Retorna productos activos disponibles para compradores.")
    public ResponseEntity<?> listarCatalogo() {
        return ResponseEntity.ok(productoService.listarCatalogo());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar producto publico", description = "Retorna detalle, imagenes, tallas, stock y vendedor de un producto.")
    public ResponseEntity<?> consultar(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.consultarPublico(id));
    }

    @GetMapping("/mis-productos")
    @Operation(summary = "Listar productos del vendedor autenticado", description = "Retorna productos creados por el vendedor actual.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> listarMisProductos(Authentication authentication) {
        return ResponseEntity.ok(productoService.listarMisProductos(authentication));
    }

    @GetMapping("/mis-estadisticas")
    @Operation(summary = "Estadisticas basicas del vendedor autenticado", description = "Retorna conteos y datos resumidos para el panel vendedor.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> misEstadisticas(Authentication authentication) {
        return ResponseEntity.ok(productoService.misEstadisticas(authentication));
    }

    @PostMapping
    @Operation(summary = "Crear producto", description = "Crea un producto con categoria, tipo, imagenes y stock por talla cuando aplica.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> crear(@Valid @RequestBody ProductoRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request, authentication));
    }

    @PostMapping("/imagenes")
    @Operation(summary = "Subir imagen de producto", description = "Guarda una imagen del producto y retorna la URL generada.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> subirImagen(@RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(Map.of("imagenUrl", fileUploadService.guardarImagen(archivo, "productos")));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto propio", description = "Actualiza informacion, imagenes y tallas de un producto del vendedor.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(productoService.actualizar(id, request, authentication));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Elimina o desactiva un producto propio del vendedor.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> eliminar(@PathVariable Long id, Authentication authentication) {
        productoService.eliminar(id, authentication);
        return ResponseEntity.ok(Map.of("message", "Producto eliminado"));
    }
}
