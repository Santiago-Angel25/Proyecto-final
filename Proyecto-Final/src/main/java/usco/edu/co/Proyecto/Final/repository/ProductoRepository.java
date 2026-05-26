package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.Producto;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByEstadoTrueOrderByFechaPublicacionDesc();

    List<Producto> findByVendedorIdOrderByFechaPublicacionDesc(Long vendedorId);
}
