package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import usco.edu.co.Proyecto.Final.dto.ImagenInicioRequest;
import usco.edu.co.Proyecto.Final.service.FileUploadService;
import usco.edu.co.Proyecto.Final.service.ImagenInicioService;

import java.util.Map;

/**
 * Expone las operaciones administrativas para editar las imagenes de la pagina principal.
 */
@RestController
@Tag(name = "Contenido visual", description = "Imagenes editables de las secciones del inicio")
public class ImagenInicioController {

    private final ImagenInicioService imagenInicioService;
    private final FileUploadService fileUploadService;

    /**
     * Inicializa ImagenInicioController con las dependencias necesarias para su funcionamiento.
     */
    public ImagenInicioController(ImagenInicioService imagenInicioService, FileUploadService fileUploadService) {
        this.imagenInicioService = imagenInicioService;
        this.fileUploadService = fileUploadService;
    }

    /**
     * Obtiene los registros disponibles de las imagenes configurables del inicio.
     */
    @GetMapping("/api/imagenes-inicio")
    @Operation(summary = "Listar imagenes del inicio", description = "Retorna las imagenes configuradas para las secciones visuales del home.")
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(imagenInicioService.listar());
    }

    /**
     * Actualiza la informacion de las imagenes configurables del inicio segun los datos recibidos.
     */
    @PutMapping("/api/admin/imagenes-inicio/{clave}")
    @Operation(summary = "Actualizar imagen del inicio", description = "Modifica URL, titulo o datos de una imagen editable del inicio.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> actualizar(
            @PathVariable String clave,
            @Valid @RequestBody ImagenInicioRequest request
    ) {
        return ResponseEntity.ok(imagenInicioService.actualizar(clave, request));
    }

    /**
     * Guarda una imagen para una seccion configurable de la pagina principal.
     */
    @PostMapping("/api/admin/imagenes-inicio/{clave}/archivo")
    @Operation(summary = "Subir archivo de imagen del inicio", description = "Guarda una imagen para una seccion del home y retorna su URL.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> subirArchivo(@PathVariable String clave, @RequestParam("archivo") MultipartFile archivo) {
        String imagenUrl = fileUploadService.guardarImagen(archivo, "inicio");
        return ResponseEntity.ok(Map.of("imagenUrl", imagenUrl));
    }
}
