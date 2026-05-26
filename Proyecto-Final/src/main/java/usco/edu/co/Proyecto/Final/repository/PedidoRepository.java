package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import usco.edu.co.Proyecto.Final.model.Pedido;

import java.math.BigDecimal;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioIdOrderByFechaPedidoDesc(Long usuarioId);

    List<Pedido> findAllByOrderByFechaPedidoDesc();

    @Query("""
            select distinct p
            from Pedido p
            join p.detalles d
            where d.producto.vendedor.id = :vendedorId
            order by p.fechaPedido desc
            """)
    List<Pedido> findPedidosPorVendedor(Long vendedorId);

    @Query("select coalesce(sum(p.total), 0) from Pedido p")
    BigDecimal totalVentas();
}
