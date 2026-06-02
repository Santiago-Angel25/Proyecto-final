package usco.edu.co.Proyecto.Final.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

/**
 * Representa el contenido editable mostrado en el footer del sitio.
 */
@Entity
@Data
public class SiteFooter {
    @Id
    private Long id = 1L;

    @Column(length = 600)
    private String descripcion = "Tu tienda online de ropa, calzado y accesorios deportivos.";

    private String hombreTitulo = "Hombre";
    private String hombreLinks = "Ropa|Calzado|Accesorios";
    private String mujerTitulo = "Mujer";
    private String mujerLinks = "Ropa|Calzado|Accesorios";
    private String ninosTitulo = "Ninos";
    private String ninosLinks = "Ropa|Calzado|Accesorios";
    private String ayudaTitulo = "Ayuda";
    private String ayudaLinks = "Contactanos|Envios|Devoluciones|Terminos y condiciones";
    @Column(columnDefinition = "TEXT")
    private String columnasExtra = "";
    private String copyright = "Â© 2026 LOGO - Todos los derechos reservados";
}
