package usco.edu.co.Proyecto.Final.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import usco.edu.co.Proyecto.Final.model.Auditoria;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.AuditoriaRepository;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;

import java.util.List;

/**
 * Registra y consulta la bitacora de acciones importantes de la aplicacion.
 */
@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Construye el servicio de auditoria.
     *
     * @param auditoriaRepository repositorio usado para guardar la bitacora
     * @param usuarioRepository repositorio usado para identificar al usuario autenticado
     */
    public AuditoriaService(AuditoriaRepository auditoriaRepository, UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Lista las acciones registradas desde la mas reciente.
     *
     * @return historial completo de auditoria
     */
    public List<Auditoria> listar() {
        return auditoriaRepository.findAllByOrderByFechaDesc();
    }

    /**
     * Registra una accion e intenta asociarla al usuario autenticado actual.
     *
     * @param accion tipo de operacion realizada
     * @param entidad tipo de registro afectado
     * @param registroId identificador del registro afectado
     * @param detalle descripcion legible de la accion
     */
    public void registrar(String accion, String entidad, Long registroId, String detalle) {
        registrar(accion, entidad, registroId, detalle, obtenerUsuarioActual());
    }

    /**
     * Registra una accion y asocia explicitamente al usuario que la realizo.
     *
     * @param accion tipo de operacion realizada
     * @param entidad tipo de registro afectado
     * @param registroId identificador del registro afectado
     * @param detalle descripcion legible de la accion
     * @param usuario usuario responsable o valor nulo si no aplica
     */
    public void registrar(String accion, String entidad, Long registroId, String detalle, Usuario usuario) {
        Auditoria auditoria = new Auditoria();
        auditoria.setAccion(accion);
        auditoria.setEntidad(entidad);
        auditoria.setRegistroId(registroId);
        auditoria.setDetalle(detalle);

        if (usuario != null) {
            auditoria.setUsuarioId(usuario.getId());
            auditoria.setUsuarioCorreo(usuario.getCorreo());
            auditoria.setUsuarioRol(usuario.getRol());
        }

        auditoriaRepository.save(auditoria);
    }

    private Usuario obtenerUsuarioActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {
            return null;
        }
        return usuarioRepository.findByCorreo(authentication.getName()).orElse(null);
    }
}
