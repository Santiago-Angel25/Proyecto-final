package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.GetMapping;
import usco.edu.co.Proyecto.Final.model.SiteFooter;
import usco.edu.co.Proyecto.Final.service.AdminService;
import usco.edu.co.Proyecto.Final.service.SiteFooterService;

/**
 * Renderiza las paginas principales y redirige al usuario segun su rol.
 */
@Controller
@Hidden
public class WebController {
    private final SiteFooterService siteFooterService;
    private final AdminService adminService;

    /**
     * Inicializa WebController con las dependencias necesarias para su funcionamiento.
     */
    public WebController(SiteFooterService siteFooterService, AdminService adminService) {
        this.siteFooterService = siteFooterService;
        this.adminService = adminService;
    }

    /**
     * Agrega la informacion del footer a las vistas renderizadas por el servidor.
     */
    @ModelAttribute("siteFooter")
    public SiteFooter siteFooter() {
        return siteFooterService.obtener();
    }

    /**
     * Muestra la pagina principal con los banners activos del carrusel.
     */
    @GetMapping({"/", "/inicio", "/index.html"})
    public String index(Model model) {
        return "index";
    }

    /**
     * Redirige al usuario autenticado hacia el panel correspondiente a su rol.
     */
    @GetMapping({"/mi-panel", "/panel"})
    public String miPanel(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            return "redirect:/login";
        }

        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_ADMINISTRADOR"))) {
            return "redirect:/panel-admin";
        }

        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_VENDEDOR"))) {
            return "redirect:/panel-vendedor";
        }

        return "redirect:/panel-comprador";
    }

    /**
     * Muestra el formulario de inicio de sesion o redirige al panel si el usuario ya ingreso.
     */
    @GetMapping({"/sesion", "/login", "/secion.html", "/html/secion.html"})
    public String sesion(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            return "redirect:/";
        }

        return "secion";
    }

    @GetMapping({
            "/registro-vendedor",
            "/vendedor/registro",
            "/vendedor.html",
            "/html/registro-vendedor.html"
    })
    /**
     * Muestra la pagina para solicitar el rol de vendedor.
     */
    public String registroVendedor() {
        return "registro-vendedor";
    }

    @GetMapping({
            "/panel-vendedor",
            "/vendedor/panel",
            "/html/panel-vendedor.html"
    })
    /**
     * Muestra el panel de gestion disponible para vendedores.
     */
    public String panelVendedor() {
        return "panel-vendedor";
    }

    @GetMapping({
            "/panel-comprador",
            "/panel-comrador",
            "/comprador/panel",
            "/html/panel-comprador.html"
    })
    /**
     * Muestra el panel de compras del usuario autenticado.
     */
    public String panelComprador() {
        return "panel-comprador";
    }

    @GetMapping({
            "/admin",
            "/panel-admin",
            "/admin/panel",
            "/html/panel-admin.html"
    })
    /**
     * Muestra el panel principal de administracion.
     */
    public String panelAdmin() {
        return "panel-admin";
    }

    @GetMapping({
            "/inicio-editor",
            "/admin/inicio-editor",
            "/html/admin-inicio-editor.html"
    })
    /**
     * Muestra el editor administrativo del contenido visual de la pagina principal.
     */
    public String adminInicioEditor(Model model) {
        model.addAttribute("bannersInicio", adminService.listarBannersActivos());
        model.addAttribute("productosInicio", adminService.listarProductos().stream()
                .filter(producto -> Boolean.TRUE.equals(producto.getEstado()))
                .limit(8)
                .toList());
        return "admin-inicio-editor";
    }

    @GetMapping({
            "/catalogo",
            "/catalogo/"
    })
    /**
     * Muestra la pagina publica del catalogo de productos.
     */
    public String catalogo() {
        return "catalogo";
    }

    @GetMapping({
            "/producto/{id}",
            "/productos/{id}"
    })
    /**
     * Muestra la pagina con la informacion detallada de un producto.
     */
    public String productoDetalle() {
        return "producto-detalle";
    }

    @GetMapping({
            "/vendedor/{id}",
            "/tienda/{id}"
    })
    /**
     * Muestra la pagina publica con la informacion de un vendedor.
     */
    public String vendedorDetalle() {
        return "vendedor-detalle";
    }

    @GetMapping({
            "/checkout",
            "/pagar"
    })
    /**
     * Muestra la pagina para confirmar y pagar los productos del carrito.
     */
    public String checkout() {
        return "checkout";
    }

    /**
     * Muestra la pagina de acceso denegado.
     */
    @GetMapping("/sin-permiso")
    public String sinPermiso() {
        return "sin-permiso";
    }

}
