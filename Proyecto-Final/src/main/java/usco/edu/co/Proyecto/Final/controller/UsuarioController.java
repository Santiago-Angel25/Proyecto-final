package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import usco.edu.co.Proyecto.Final.dto.LoginRequest;
import usco.edu.co.Proyecto.Final.dto.CambiarPasswordRequest;
import usco.edu.co.Proyecto.Final.dto.UsuarioPerfilRequest;
import usco.edu.co.Proyecto.Final.dto.UsuarioRegistroRequest;
import usco.edu.co.Proyecto.Final.service.UsuarioService;
import usco.edu.co.Proyecto.Final.service.FileUploadService;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Expone las operaciones de registro, inicio de sesion y actualizacion del perfil.
 */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Registro, login y consulta de usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final FileUploadService fileUploadService;

    /**
     * Inicializa UsuarioController con las dependencias necesarias para su funcionamiento.
     */
    public UsuarioController(UsuarioService usuarioService, FileUploadService fileUploadService) {
        this.usuarioService = usuarioService;
        this.fileUploadService = fileUploadService;
    }

    /**
     * Registra la informacion necesaria en los usuarios.
     */
    @PostMapping
    @Operation(summary = "Registrar comprador", description = "Crea un usuario con rol COMPRADOR y contrasena cifrada")
    public ResponseEntity<?> registrar(@Valid @RequestBody UsuarioRegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrar(request));
    }

    /**
     * Valida las credenciales, inicia la sesion del usuario y genera su token de acceso.
     */
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion", description = "Valida credenciales y crea una sesion autenticada")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        return ResponseEntity.ok(usuarioService.login(request, servletRequest));
    }

    /**
     * Obtiene un usuario registrado a partir de su identificador.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuario por id", description = "Consulta basica de un usuario registrado.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> getUsuarioPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    /**
     * Obtiene el usuario autenticado actualmente o informa si la sesion no es valida.
     */
    @GetMapping("/actual")
    @Operation(summary = "Usuario autenticado actual", description = "Retorna los datos del usuario logueado o 204 si no hay sesion.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> getUsuarioActual(Authentication authentication) {
        var usuario = usuarioService.obtenerUsuarioActual(authentication);
        return usuario == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(usuario);
    }

    /**
     * Obtiene un usuario registrado a partir de su correo electronico.
     */
    @GetMapping
    @Operation(summary = "Buscar usuario por correo", description = "Busca un usuario por correo electronico.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> getUsuarioPorCorreo(@RequestParam String correo) {
        return ResponseEntity.ok(usuarioService.buscarPorCorreo(correo));
    }

    /**
     * Actualiza los datos editables del perfil del usuario autenticado.
     */
    @PutMapping("/actual")
    @Operation(summary = "Actualizar perfil", description = "Actualiza datos personales y foto URL del usuario autenticado.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> actualizarPerfil(Authentication authentication, @Valid @RequestBody UsuarioPerfilRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarPerfil(authentication, request));
    }

    /**
     * Valida la contrasena actual y almacena la nueva contrasena de forma segura.
     */
    @PutMapping("/actual/password")
    @Operation(summary = "Cambiar contrasena", description = "Valida la contrasena actual y guarda una nueva contrasena cifrada.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> cambiarPassword(Authentication authentication, @Valid @RequestBody CambiarPasswordRequest request) {
        usuarioService.cambiarPassword(authentication, request);
        return ResponseEntity.ok(Map.of("message", "Contrasena actualizada"));
    }

    /**
     * Guarda la imagen de perfil cargada por el usuario.
     */
    @PostMapping("/actual/foto")
    @Operation(summary = "Subir foto de perfil", description = "Guarda una imagen de perfil y retorna su URL.")
    @SecurityRequirement(name = "sessionAuth")
    public ResponseEntity<?> subirFoto(@RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(Map.of("imagenUrl", fileUploadService.guardarImagen(archivo, "usuarios")));
    }
}
