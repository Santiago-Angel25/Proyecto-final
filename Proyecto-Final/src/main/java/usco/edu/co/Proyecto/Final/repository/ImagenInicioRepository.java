package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.ImagenInicio;

import java.util.Optional;

/**
 * Permite consultar y almacenar las imagenes de inicio en la base de datos.
 */
public interface ImagenInicioRepository extends JpaRepository<ImagenInicio, Long> {
    /**
     * Busca una imagen editable mediante la clave de su seccion.
     */
    Optional<ImagenInicio> findByClave(String clave);
}
