package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.Comentario;

import java.util.List;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {
    List<Comentario> findByProductoIdOrderByFechaComentarioDesc(Long productoId);

    List<Comentario> findByProductoVendedorIdOrderByFechaComentarioDesc(Long vendedorId);
}
