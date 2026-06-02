package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.Producto;

import java.util.List;

/**
 * Permite consultar y almacenar los productos en la base de datos.
 */
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    /**
     * Obtiene los productos activos desde el publicado mas recientemente.
     */
    List<Producto> findByEstadoTrueOrderByFechaPublicacionDesc();

    /**
     * Obtiene los productos publicados por un vendedor desde el mas reciente.
     */
    List<Producto> findByVendedorIdOrderByFechaPublicacionDesc(Long vendedorId);
}
