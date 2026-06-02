package usco.edu.co.Proyecto.Final.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.model.Comentario;
import usco.edu.co.Proyecto.Final.model.Producto;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.ComentarioRepository;
import usco.edu.co.Proyecto.Final.repository.DetallePedidoRepository;
import usco.edu.co.Proyecto.Final.repository.ProductoRepository;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;

import java.util.List;
import java.util.Map;

/**
 * Construye el perfil publico de un vendedor con sus productos y valoraciones.
 */
@Service
public class VendedorPerfilService {
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final ComentarioRepository comentarioRepository;

    /**
     * Inicializa VendedorPerfilService con las dependencias necesarias para su funcionamiento.
     */
    public VendedorPerfilService(
            UsuarioRepository usuarioRepository,
            ProductoRepository productoRepository,
            DetallePedidoRepository detallePedidoRepository,
            ComentarioRepository comentarioRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.comentarioRepository = comentarioRepository;
    }

    /**
     * Obtiene la informacion publica, los productos y las valoraciones de un vendedor.
     */
    public Map<String, Object> perfil(Long vendedorId) {
        Usuario vendedor = usuarioRepository.findById(vendedorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vendedor no encontrado"));
        List<Producto> productos = productoRepository.findByVendedorIdOrderByFechaPublicacionDesc(vendedorId)
                .stream()
                .filter(producto -> Boolean.TRUE.equals(producto.getEstado()))
                .toList();
        List<Comentario> comentarios = comentarioRepository.findByProductoVendedorIdOrderByFechaComentarioDesc(vendedorId);
        double promedio = comentarios.stream()
                .mapToInt(comentario -> comentario.getCalificacion() == null ? 0 : comentario.getCalificacion())
                .average()
                .orElse(0);

        return Map.of(
                "vendedor", vendedor,
                "productos", productos,
                "productosPublicados", productos.size(),
                "productosVendidos", detallePedidoRepository.cantidadVendidaPorVendedor(vendedorId),
                "resenas", comentarios,
                "promedio", promedio
        );
    }
}
