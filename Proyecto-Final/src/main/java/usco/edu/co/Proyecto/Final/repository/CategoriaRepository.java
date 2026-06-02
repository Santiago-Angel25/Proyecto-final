package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.Categoria;

import java.util.Optional;

/**
 * Permite consultar y almacenar las categorias de productos en la base de datos.
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    /**
     * Busca una categoria por su nombre sin diferenciar mayusculas y minusculas.
     */
    Optional<Categoria> findByNombreCategoriaIgnoreCase(String nombreCategoria);
}
