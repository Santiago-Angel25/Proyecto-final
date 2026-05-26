package usco.edu.co.Proyecto.Final.service;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.dto.RechazarSolicitudRequest;
import usco.edu.co.Proyecto.Final.dto.SolicitudVendedorRequest;
import usco.edu.co.Proyecto.Final.model.SolicitudVendedor;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.SolicitudVendedorRepository;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;

import java.util.List;

@Service
public class SolicitudVendedorService {

    private final SolicitudVendedorRepository solicitudRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuthUsuarioService authUsuarioService;

    public SolicitudVendedorService(
            SolicitudVendedorRepository solicitudRepository,
            UsuarioRepository usuarioRepository,
            AuthUsuarioService authUsuarioService
    ) {
        this.solicitudRepository = solicitudRepository;
        this.usuarioRepository = usuarioRepository;
        this.authUsuarioService = authUsuarioService;
    }

    public List<SolicitudVendedor> listar() {
        return solicitudRepository.findAll();
    }

    public SolicitudVendedor crear(SolicitudVendedorRequest request, Authentication authentication) {
        Usuario usuario = authUsuarioService.obtenerUsuario(authentication);
        if ("VENDEDOR".equalsIgnoreCase(usuario.getRol())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya tiene rol de vendedor");
        }

        if (solicitudRepository.findByUsuarioId(usuario.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya tienes una solicitud registrada");
        }

        SolicitudVendedor solicitud = new SolicitudVendedor();
        solicitud.setNombreTienda(request.nombreTienda().trim());
        solicitud.setCategoriaTienda(request.categoriaTienda().trim());
        solicitud.setWhatsappTienda(request.whatsappTienda().trim());
        solicitud.setDescripcionTienda(request.descripcionTienda().trim());
        solicitud.setEstado("PENDIENTE");
        solicitud.setUsuario(usuario);

        usuario.setSolicitudVendedor(solicitud);
        return solicitudRepository.save(solicitud);
    }

    public SolicitudVendedor aprobar(Long id) {
        SolicitudVendedor solicitud = buscarSolicitud(id);
        Usuario usuario = solicitud.getUsuario();
        usuario.setRol("VENDEDOR");
        solicitud.setEstado("APROBADA");
        usuarioRepository.save(usuario);
        return solicitudRepository.save(solicitud);
    }

    public SolicitudVendedor rechazar(Long id, RechazarSolicitudRequest request) {
        SolicitudVendedor solicitud = buscarSolicitud(id);
        solicitud.setEstado("RECHAZADA");
        solicitud.setObservacion(request == null ? "" : request.observacion());
        return solicitudRepository.save(solicitud);
    }

    private SolicitudVendedor buscarSolicitud(Long id) {
        return solicitudRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));
    }
}
