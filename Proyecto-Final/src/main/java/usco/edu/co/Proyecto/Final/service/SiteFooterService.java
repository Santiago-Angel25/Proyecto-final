package usco.edu.co.Proyecto.Final.service;

import org.springframework.stereotype.Service;
import usco.edu.co.Proyecto.Final.dto.SiteFooterRequest;
import usco.edu.co.Proyecto.Final.model.SiteFooter;
import usco.edu.co.Proyecto.Final.repository.SiteFooterRepository;

@Service
public class SiteFooterService {
    private final SiteFooterRepository repository;

    public SiteFooterService(SiteFooterRepository repository) {
        this.repository = repository;
    }

    public SiteFooter obtener() {
        return repository.findById(1L).orElseGet(() -> repository.save(new SiteFooter()));
    }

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
        return repository.save(footer);
    }

    private String valor(String nuevo, String actual) {
        return nuevo == null || nuevo.isBlank() ? actual : nuevo.trim();
    }
}
