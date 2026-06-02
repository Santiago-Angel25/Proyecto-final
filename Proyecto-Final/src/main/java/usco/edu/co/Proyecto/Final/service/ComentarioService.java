package usco.edu.co.Proyecto.Final.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.dto.ComentarioRequest;
import usco.edu.co.Proyecto.Final.model.Comentario;
import usco.edu.co.Proyecto.Final.model.Producto;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.ComentarioRepository;
import usco.edu.co.Proyecto.Final.repository.DetallePedidoRepository;
import usco.edu.co.Proyecto.Final.repository.ProductoRepository;

import java.util.List;

/**
 * Gestiona la consulta y publicacion de comentarios sobre productos comprados.
 */
@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final ProductoRepository productoRepository;
    private final AuthUsuarioService authUsuarioService;
    private final DetallePedidoRepository detallePedidoRepository;
    private final AuditoriaService auditoriaService;

    /**
     * Inicializa ComentarioService con las dependencias necesarias para su funcionamiento.
     */
    public ComentarioService(
            ComentarioRepository comentarioRepository,
            ProductoRepository productoRepository,
            AuthUsuarioService authUsuarioService,
            DetallePedidoRepository detallePedidoRepository,
            AuditoriaService auditoriaService
    ) {
        this.comentarioRepository = comentarioRepository;
        this.productoRepository = productoRepository;
        this.authUsuarioService = authUsuarioService;
        this.detallePedidoRepository = detallePedidoRepository;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Obtiene los comentarios publicados para un producto, ordenados desde el mas reciente.
     */
    public List<Comentario> listarPorProducto(Long productoId) {
        return comentarioRepository.findByProductoIdOrderByFechaComentarioDesc(productoId);
    }

    /**
     * Valida los datos recibidos y crea un nuevo registro relacionado con los comentarios de productos.
     */
    public Comentario crear(ComentarioRequest request, Authentication authentication) {
        Usuario usuario = authUsuarioService.obtenerUsuario(authentication);
        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        if (!detallePedidoRepository.existsProductoEntregadoParaUsuario(producto.getId(), usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes comentar productos de pedidos entregados");
        }

        Comentario comentario = new Comentario();
        comentario.setUsuario(usuario);
        comentario.setProducto(producto);
        comentario.setComentario(request.comentario().trim());
        comentario.setCalificacion(request.calificacion());
        Comentario guardado = comentarioRepository.save(comentario);
        auditoriaService.registrar("CREAR", "COMENTARIO", guardado.getId(), "Comentario creado para producto " + producto.getId(), usuario);
        return guardado;
    }
}
