package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import usco.edu.co.Proyecto.Final.dto.BannerCarruselRequest;
import usco.edu.co.Proyecto.Final.dto.EstadoEnvioRequest;
import usco.edu.co.Proyecto.Final.dto.SiteFooterRequest;
import usco.edu.co.Proyecto.Final.service.AdminService;
import usco.edu.co.Proyecto.Final.service.AuditoriaService;
import usco.edu.co.Proyecto.Final.service.FileUploadService;
import usco.edu.co.Proyecto.Final.service.PedidoService;
import usco.edu.co.Proyecto.Final.service.ReporteService;
import usco.edu.co.Proyecto.Final.service.SiteFooterService;

import java.util.Map;

/**
 * Expone las operaciones administrativas para supervisar usuarios, productos, pedidos, contenido y auditorias.
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administracion", description = "Estadisticas, usuarios, productos, pedidos, banners, uploads y footer del administrador")
@SecurityRequirement(name = "sessionAuth")
public class AdminController {

    private final AdminService adminService;
    private final FileUploadService fileUploadService;
    private final PedidoService pedidoService;
    private final ReporteService reporteService;
    private final SiteFooterService siteFooterService;
    private final AuditoriaService auditoriaService;

    /**
     * Inicializa AdminController con las dependencias necesarias para su funcionamiento.
     */
    public AdminController(AdminService adminService, FileUploadService fileUploadService, PedidoService pedidoService, ReporteService reporteService, SiteFooterService siteFooterService, AuditoriaService auditoriaService) {
        this.adminService = adminService;
        this.fileUploadService = fileUploadService;
        this.pedidoService = pedidoService;
        this.reporteService = reporteService;
        this.siteFooterService = siteFooterService;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Obtiene las estadisticas principales de la administracion de la tienda.
     */
    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadisticas del administrador", description = "Retorna conteos y ventas globales para el panel admin.")
    public ResponseEntity<?> estadisticas() {
        return ResponseEntity.ok(adminService.estadisticas());
    }

    /**
     * Obtiene la lista de usuarios registrados en la aplicacion.
     */
    @GetMapping("/usuarios")
    @Operation(summary = "Listar usuarios registrados", description = "Endpoint restringido a administradores.")
    public ResponseEntity<?> listarUsuarios() {
        return ResponseEntity.ok(adminService.listarUsuarios());
    }

    /**
     * Obtiene el historial de auditoria ordenado desde el registro mas reciente.
     */
    @GetMapping("/auditorias")
    @Operation(summary = "Listar auditorias", description = "Retorna el historial de cambios importantes ordenado desde el mas reciente.")
    public ResponseEntity<?> listarAuditorias() {
        return ResponseEntity.ok(auditoriaService.listar());
    }

    /**
     * Obtiene la lista completa de productos para su supervision administrativa.
     */
    @GetMapping("/productos")
    @Operation(summary = "Listar productos para supervision", description = "Retorna productos publicados con informacion de vendedor y categoria.")
    public ResponseEntity<?> listarProductos() {
        return ResponseEntity.ok(adminService.listarProductos());
    }

    /**
     * Obtiene todos los pedidos registrados en la aplicacion.
     */
    @GetMapping("/pedidos")
    @Operation(summary = "Listar todos los pedidos", description = "Permite al administrador ver pedidos de todos los compradores.")
    public ResponseEntity<?> listarPedidos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    /**
     * Descarga el reporte PDF con todos los pedidos de la tienda.
     */
    @GetMapping("/reportes/pedidos/pdf")
    @Operation(summary = "Descargar reporte PDF de pedidos", description = "Genera un reporte JasperReports con todos los pedidos del sistema.")
    public ResponseEntity<byte[]> descargarReportePedidos() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte-admin-pedidos.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(reporteService.generarReporteAdminPedidos());
    }

    /**
     * Actualiza el estado de envio de un pedido desde el panel administrativo.
     */
    @PatchMapping("/pedidos/{id}/estado-envio")
    @Operation(summary = "Actualizar estado de envio como administrador", description = "Permite cambiar el estado de envio de cualquier pedido.")
    public ResponseEntity<?> actualizarEstadoPedido(@PathVariable Long id, @Valid @RequestBody EstadoEnvioRequest request) {
        return ResponseEntity.ok(pedidoService.actualizarEstadoEnvioAdmin(id, request));
    }

    /**
     * Obtiene todos los banners para que el administrador pueda gestionarlos.
     */
    @GetMapping("/banners")
    @Operation(summary = "Listar banners del carrusel", description = "Retorna banners activos e inactivos para edicion.")
    public ResponseEntity<?> listarBanners() {
        return ResponseEntity.ok(adminService.listarBanners());
    }

    /**
     * Crea un nuevo banner para el carrusel de la pagina principal.
     */
    @PostMapping("/banners")
    @Operation(summary = "Crear banner", description = "Crea un banner para el carrusel principal.")
    public ResponseEntity<?> crearBanner(@Valid @RequestBody BannerCarruselRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.crearBanner(request));
    }

    /**
     * Actualiza la informacion de un banner existente.
     */
    @PutMapping("/banners/{id}")
    @Operation(summary = "Actualizar banner", description = "Modifica titulo, imagen, enlace, boton y estado del banner.")
    public ResponseEntity<?> actualizarBanner(@PathVariable Long id, @Valid @RequestBody BannerCarruselRequest request) {
        return ResponseEntity.ok(adminService.actualizarBanner(id, request));
    }

    /**
     * Elimina un banner del carrusel.
     */
    @DeleteMapping("/banners/{id}")
    @Operation(summary = "Eliminar banner", description = "Elimina un banner del carrusel.")
    public ResponseEntity<?> eliminarBanner(@PathVariable Long id) {
        adminService.eliminarBanner(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Guarda una imagen cargada desde el panel administrativo.
     */
    @PostMapping("/uploads")
    @Operation(summary = "Subir imagen administrativa", description = "Guarda una imagen para banners, inicio visual u otros recursos del admin.")
    public ResponseEntity<?> subirImagenAdmin(@RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(Map.of("imagenUrl", fileUploadService.guardarImagen(archivo, "admin")));
    }

    /**
     * Obtiene la administracion de la tienda almacenado actualmente.
     */
    @GetMapping("/footer")
    @Operation(summary = "Obtener footer editable", description = "Retorna la configuracion editable del footer.")
    public ResponseEntity<?> obtenerFooter() {
        return ResponseEntity.ok(siteFooterService.obtener());
    }

    /**
     * Guarda o actualiza la informacion de la administracion de la tienda.
     */
    @PutMapping("/footer")
    @Operation(summary = "Guardar footer editable", description = "Actualiza columnas, descripcion, links y copyright del footer.")
    public ResponseEntity<?> guardarFooter(@Valid @RequestBody SiteFooterRequest request) {
        return ResponseEntity.ok(siteFooterService.guardar(request));
    }
}
