package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import usco.edu.co.Proyecto.Final.model.Devolucion;

import java.util.List;

/**
 * Permite consultar y almacenar las devoluciones en la base de datos.
 */
public interface DevolucionRepository extends JpaRepository<Devolucion, Long> {
    /**
     * Comprueba si un producto comprado ya tiene una solicitud de devolucion.
     */
    boolean existsByDetallePedidoId(Long detallePedidoId);

    /**
     * Obtiene las devoluciones solicitadas por un comprador desde la mas reciente.
     */
    List<Devolucion> findByDetallePedidoPedidoUsuarioIdOrderByFechaSolicitudDesc(Long usuarioId);

    /**
     * Obtiene todas las devoluciones desde la mas reciente.
     */
    List<Devolucion> findAllByOrderByFechaSolicitudDesc();

    /**
     * Obtiene las devoluciones asociadas con productos de un vendedor.
     */
    @Query("""
            select d
            from Devolucion d
            where d.detallePedido.producto.vendedor.id = :vendedorId
            order by d.fechaSolicitud desc
            """)
    List<Devolucion> findByVendedorId(Long vendedorId);
}
