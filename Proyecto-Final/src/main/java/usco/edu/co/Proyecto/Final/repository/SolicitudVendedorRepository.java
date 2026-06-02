package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.SolicitudVendedor;

import java.util.Optional;

/**
 * Permite consultar y almacenar las solicitudes de vendedor en la base de datos.
 */
public interface SolicitudVendedorRepository extends JpaRepository<SolicitudVendedor, Long> {
    /**
     * Busca la solicitud de vendedor asociada con un usuario.
     */
    Optional<SolicitudVendedor> findByUsuarioId(Long usuarioId);
}
