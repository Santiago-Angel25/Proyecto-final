package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import usco.edu.co.Proyecto.Final.model.DetallePedido;

import java.math.BigDecimal;
import java.util.List;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
    @Query("""
            select d.producto.nombreProducto, sum(d.cantidad)
            from DetallePedido d
            group by d.producto.nombreProducto
            order by sum(d.cantidad) desc
            """)
    List<Object[]> productosMasVendidos();

    @Query("""
            select d.producto.vendedor.id, d.producto.vendedor.nombre, coalesce(sum(d.subtotal), 0)
            from DetallePedido d
            group by d.producto.vendedor.id, d.producto.vendedor.nombre
            order by coalesce(sum(d.subtotal), 0) desc
            """)
    List<Object[]> ventasPorVendedor();

    @Query("select coalesce(sum(d.subtotal), 0) from DetallePedido d where d.producto.vendedor.id = :vendedorId")
    BigDecimal totalVentasPorVendedor(Long vendedorId);

    @Query("""
            select count(d) > 0
            from DetallePedido d
            where d.producto.id = :productoId
              and d.pedido.usuario.id = :usuarioId
              and upper(d.pedido.estadoEnvio) = 'ENTREGADO'
            """)
    boolean existsProductoEntregadoParaUsuario(Long productoId, Long usuarioId);

    @Query("select coalesce(sum(d.cantidad), 0) from DetallePedido d where d.producto.vendedor.id = :vendedorId")
    Long cantidadVendidaPorVendedor(Long vendedorId);
}
