package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.Comentario;

import java.util.List;

/**
 * Permite consultar y almacenar los comentarios en la base de datos.
 */
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {
    /**
     * Obtiene los comentarios de un producto desde el mas reciente.
     */
    List<Comentario> findByProductoIdOrderByFechaComentarioDesc(Long productoId);

    /**
     * Obtiene los comentarios publicados en productos de un vendedor.
     */
    List<Comentario> findByProductoVendedorIdOrderByFechaComentarioDesc(Long vendedorId);
}
