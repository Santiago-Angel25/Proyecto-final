package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.BannerCarrusel;

import java.util.List;

/**
 * Permite consultar y almacenar los banners del carrusel en la base de datos.
 */
public interface BannerCarruselRepository extends JpaRepository<BannerCarrusel, Long> {
    /**
     * Obtiene los banners habilitados para mostrarlos en la pagina principal.
     */
    List<BannerCarrusel> findByActivoTrue();
}
