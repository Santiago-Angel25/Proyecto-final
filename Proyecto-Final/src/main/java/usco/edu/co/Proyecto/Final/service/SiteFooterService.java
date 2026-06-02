package usco.edu.co.Proyecto.Final.service;

import org.springframework.stereotype.Service;
import usco.edu.co.Proyecto.Final.dto.SiteFooterRequest;
import usco.edu.co.Proyecto.Final.model.SiteFooter;
import usco.edu.co.Proyecto.Final.repository.SiteFooterRepository;

/**
 * Gestiona la informacion editable que aparece en el footer del sitio.
 */
@Service
public class SiteFooterService {
    private final SiteFooterRepository repository;
    private final AuditoriaService auditoriaService;

    /**
     * Inicializa SiteFooterService con las dependencias necesarias para su funcionamiento.
     */
    public SiteFooterService(SiteFooterRepository repository, AuditoriaService auditoriaService) {
        this.repository = repository;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Obtiene el footer del sitio almacenado actualmente.
     */
    public SiteFooter obtener() {
        return repository.findById(1L).orElseGet(() -> repository.save(new SiteFooter()));
    }

    /**
     * Guarda o actualiza la informacion del footer del sitio.
     */
    public SiteFooter guardar(SiteFooterRequest request) {
        SiteFooter footer = obtener();
        footer.setDescripcion(valor(request.descripcion(), footer.getDescripcion()));
        footer.setHombreTitulo(valor(request.hombreTitulo(), footer.getHombreTitulo()));
        footer.setHombreLinks(valor(request.hombreLinks(), footer.getHombreLinks()));
        footer.setMujerTitulo(valor(request.mujerTitulo(), footer.getMujerTitulo()));
        footer.setMujerLinks(valor(request.mujerLinks(), footer.getMujerLinks()));
        footer.setNinosTitulo(valor(request.ninosTitulo(), footer.getNinosTitulo()));
        footer.setNinosLinks(valor(request.ninosLinks(), footer.getNinosLinks()));
        footer.setAyudaTitulo(valor(request.ayudaTitulo(), footer.getAyudaTitulo()));
        footer.setAyudaLinks(valor(request.ayudaLinks(), footer.getAyudaLinks()));
        footer.setColumnasExtra(request.columnasExtra() == null ? "" : request.columnasExtra().trim());
        footer.setCopyright(valor(request.copyright(), footer.getCopyright()));
        SiteFooter guardado = repository.save(footer);
        auditoriaService.registrar("ACTUALIZAR", "SITE_FOOTER", guardado.getId(), "Footer actualizado");
        return guardado;
    }

    private String valor(String nuevo, String actual) {
        return nuevo == null || nuevo.isBlank() ? actual : nuevo.trim();
    }
}
