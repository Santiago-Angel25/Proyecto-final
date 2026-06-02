package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.SiteFooter;

/**
 * Permite consultar y almacenar el contenido del footer en la base de datos.
 */
public interface SiteFooterRepository extends JpaRepository<SiteFooter, Long> {
}
