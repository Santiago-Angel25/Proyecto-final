package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import usco.edu.co.Proyecto.Final.model.Pedido;

import java.math.BigDecimal;
import java.util.List;

/**
 * Permite consultar y almacenar los pedidos en la base de datos.
 */
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    /**
     * Obtiene el historial de pedidos de un comprador desde el mas reciente.
     */
    List<Pedido> findByUsuarioIdOrderByFechaPedidoDesc(Long usuarioId);

    /**
     * Obtiene todos los pedidos desde el mas reciente.
     */
    List<Pedido> findAllByOrderByFechaPedidoDesc();

    /**
     * Obtiene los pedidos que incluyen productos de un vendedor.
     */
    @Query("""
            select distinct p
            from Pedido p
            join p.detalles d
            where d.producto.vendedor.id = :vendedorId
            order by p.fechaPedido desc
            """)
    List<Pedido> findPedidosPorVendedor(Long vendedorId);

    /**
     * Calcula el valor total vendido en la tienda.
     */
    @Query("select coalesce(sum(p.total), 0) from Pedido p")
    BigDecimal totalVentas();
}
