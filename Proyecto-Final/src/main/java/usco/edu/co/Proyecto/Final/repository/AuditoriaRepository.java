package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.Auditoria;

import java.util.List;

/**
 * Repositorio de persistencia para consultar la bitacora de auditoria.
 */
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    /**
     * Recupera las acciones ordenadas desde la mas reciente.
     *
     * @return historial completo de auditoria
     */
    List<Auditoria> findAllByOrderByFechaDesc();
}
