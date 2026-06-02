package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.Size;

/**
 * Agrupa los textos y enlaces editables del footer del sitio.
 */
public record SiteFooterRequest(
        @Size(max = 600) String descripcion,
        @Size(max = 80) String hombreTitulo,
        @Size(max = 500) String hombreLinks,
        @Size(max = 80) String mujerTitulo,
        @Size(max = 500) String mujerLinks,
        @Size(max = 80) String ninosTitulo,
        @Size(max = 500) String ninosLinks,
        @Size(max = 80) String ayudaTitulo,
        @Size(max = 500) String ayudaLinks,
        @Size(max = 2000) String columnasExtra,
        @Size(max = 160) String copyright
) {
}
