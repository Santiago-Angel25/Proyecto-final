package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.BannerCarrusel;

import java.util.List;

public interface BannerCarruselRepository extends JpaRepository<BannerCarrusel, Long> {
    List<BannerCarrusel> findByActivoTrue();
}
