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

@Controller
@Hidden
public class WebController {
    private final SiteFooterService siteFooterService;
    private final AdminService adminService;

    public WebController(SiteFooterService siteFooterService, AdminService adminService) {
        this.siteFooterService = siteFooterService;
        this.adminService = adminService;
    }

    @ModelAttribute("siteFooter")
    public SiteFooter siteFooter() {
        return siteFooterService.obtener();
    }

    @GetMapping({"/", "/inicio", "/index.html"})
    public String index(Model model) {
        return "index";
    }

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
    public String registroVendedor() {
        return "registro-vendedor";
    }

    @GetMapping({
            "/panel-vendedor",
            "/vendedor/panel",
            "/html/panel-vendedor.html"
    })
    public String panelVendedor() {
        return "panel-vendedor";
    }

    @GetMapping({
            "/panel-comprador",
            "/panel-comrador",
            "/comprador/panel",
            "/html/panel-comprador.html"
    })
    public String panelComprador() {
        return "panel-comprador";
    }

    @GetMapping({
            "/admin",
            "/panel-admin",
            "/admin/panel",
            "/html/panel-admin.html"
    })
    public String panelAdmin() {
        return "panel-admin";
    }

    @GetMapping({
            "/inicio-editor",
            "/admin/inicio-editor",
            "/html/admin-inicio-editor.html"
    })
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
    public String catalogo() {
        return "catalogo";
    }

    @GetMapping({
            "/producto/{id}",
            "/productos/{id}"
    })
    public String productoDetalle() {
        return "producto-detalle";
    }

    @GetMapping({
            "/vendedor/{id}",
            "/tienda/{id}"
    })
    public String vendedorDetalle() {
        return "vendedor-detalle";
    }

    @GetMapping({
            "/checkout",
            "/pagar"
    })
    public String checkout() {
        return "checkout";
    }

    @GetMapping("/sin-permiso")
    public String sinPermiso() {
        return "sin-permiso";
    }

}
