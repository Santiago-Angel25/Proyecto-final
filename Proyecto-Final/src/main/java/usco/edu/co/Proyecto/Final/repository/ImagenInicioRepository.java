package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.ImagenInicio;

import java.util.Optional;

public interface ImagenInicioRepository extends JpaRepository<ImagenInicio, Long> {
    Optional<ImagenInicio> findByClave(String clave);
}
