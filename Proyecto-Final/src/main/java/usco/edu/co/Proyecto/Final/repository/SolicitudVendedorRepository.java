package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.SolicitudVendedor;

import java.util.Optional;

public interface SolicitudVendedorRepository extends JpaRepository<SolicitudVendedor, Long> {
    Optional<SolicitudVendedor> findByUsuarioId(Long usuarioId);
}