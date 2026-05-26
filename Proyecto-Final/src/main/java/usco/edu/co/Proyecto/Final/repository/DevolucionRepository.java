package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import usco.edu.co.Proyecto.Final.model.Devolucion;

import java.util.List;

public interface DevolucionRepository extends JpaRepository<Devolucion, Long> {
    boolean existsByDetallePedidoId(Long detallePedidoId);

    List<Devolucion> findByDetallePedidoPedidoUsuarioIdOrderByFechaSolicitudDesc(Long usuarioId);

    List<Devolucion> findAllByOrderByFechaSolicitudDesc();

    @Query("""
            select d
            from Devolucion d
            where d.detallePedido.producto.vendedor.id = :vendedorId
            order by d.fechaSolicitud desc
            """)
    List<Devolucion> findByVendedorId(Long vendedorId);
}
