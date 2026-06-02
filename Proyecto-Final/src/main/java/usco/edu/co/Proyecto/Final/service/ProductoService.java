package usco.edu.co.Proyecto.Final.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.dto.ProductoRequest;
import usco.edu.co.Proyecto.Final.model.Categoria;
import usco.edu.co.Proyecto.Final.model.Producto;
import usco.edu.co.Proyecto.Final.model.ProductoTalla;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.CategoriaRepository;
import usco.edu.co.Proyecto.Final.repository.DetallePedidoRepository;
import usco.edu.co.Proyecto.Final.repository.ProductoRepository;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;

import java.util.List;
import java.util.Map;

/**
 * Gestiona el catalogo, el inventario y las publicaciones de los vendedores.
 */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final AuditoriaService auditoriaService;

    /**
     * Inicializa ProductoService con las dependencias necesarias para su funcionamiento.
     */
    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            UsuarioRepository usuarioRepository,
            DetallePedidoRepository detallePedidoRepository,
            AuditoriaService auditoriaService
    ) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Obtiene los productos activos que pueden mostrarse en el catalogo publico.
     */
    public List<Producto> listarCatalogo() {
        return productoRepository.findByEstadoTrueOrderByFechaPublicacionDesc();
    }

    /**
     * Obtiene la informacion publica de un producto activo a partir de su identificador.
     */
    public Producto consultarPublico(Long id) {
        Producto producto = buscarProducto(id);
        if (!Boolean.TRUE.equals(producto.getEstado())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }
        return producto;
    }

    /**
     * Obtiene los productos publicados por el vendedor autenticado.
     */
    public List<Producto> listarMisProductos(Authentication authentication) {
        Usuario vendedor = obtenerUsuarioAutenticado(authentication);
        return productoRepository.findByVendedorIdOrderByFechaPublicacionDesc(vendedor.getId())
                .stream()
                .filter(p -> Boolean.TRUE.equals(p.getEstado()))
                .toList();
    }

    /**
     * Calcula las estadisticas basicas del vendedor autenticado.
     */
    public Map<String, Object> misEstadisticas(Authentication authentication) {
        Usuario vendedor = obtenerUsuarioAutenticado(authentication);
        return Map.of(
                "productosPublicados", productoRepository.findByVendedorIdOrderByFechaPublicacionDesc(vendedor.getId()).size(),
                "totalVentas", detallePedidoRepository.totalVentasPorVendedor(vendedor.getId())
        );
    }

    /**
     * Valida los datos recibidos y crea un nuevo registro relacionado con los productos.
     */
    public Producto crear(ProductoRequest request, Authentication authentication) {
        Usuario vendedor = obtenerUsuarioAutenticado(authentication);
        Producto producto = new Producto();
        aplicarDatos(producto, request);
        producto.setVendedor(vendedor);
        Producto guardado = productoRepository.save(producto);
        auditoriaService.registrar("CREAR", "PRODUCTO", guardado.getId(), "Producto creado: " + guardado.getNombreProducto(), vendedor);
        return guardado;
    }

    /**
     * Actualiza la informacion de los productos segun los datos recibidos.
     */
    public Producto actualizar(Long id, ProductoRequest request, Authentication authentication) {
        Usuario vendedor = obtenerUsuarioAutenticado(authentication);
        Producto producto = buscarProducto(id);

        if (!producto.getVendedor().getId().equals(vendedor.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes editar este producto");
        }

        aplicarDatos(producto, request);
        Producto guardado = productoRepository.save(producto);
        auditoriaService.registrar("ACTUALIZAR", "PRODUCTO", guardado.getId(), "Producto actualizado: " + guardado.getNombreProducto(), vendedor);
        return guardado;
    }

    /**
     * Desactiva un producto sin eliminar permanentemente su informacion de la base de datos.
     */
    public void eliminar(Long id, Authentication authentication) {
        Usuario usuario = obtenerUsuarioAutenticado(authentication);
        Producto producto = buscarProducto(id);
        boolean esAdmin = "ADMIN".equalsIgnoreCase(usuario.getRol()) || "ADMINISTRADOR".equalsIgnoreCase(usuario.getRol());
        boolean esDueno = producto.getVendedor().getId().equals(usuario.getId());

        if (!esAdmin && !esDueno) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes eliminar este producto");
        }

        producto.setEstado(false);
        productoRepository.save(producto);
        auditoriaService.registrar("ELIMINAR_LOGICO", "PRODUCTO", producto.getId(), "Producto desactivado: " + producto.getNombreProducto(), usuario);
    }

    private Producto buscarProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    private void aplicarDatos(Producto producto, ProductoRequest request) {
        producto.setNombreProducto(request.nombreProducto().trim());
        producto.setDescripcion(request.descripcion().trim());
        producto.setTecnologia(request.tecnologia() == null ? "" : request.tecnologia().trim());
        producto.setPrecio(request.precio());
        producto.setImagenUrl(request.imagenUrl() == null ? "" : request.imagenUrl().trim());
        producto.setImagenesUrl(request.imagenesUrl() == null ? "" : request.imagenesUrl().trim());
        producto.setCategoria(obtenerOCrearCategoria(request.categoria()));
        aplicarTallas(producto, request);
    }

    private void aplicarTallas(Producto producto, ProductoRequest request) {
        producto.getTallasStock().clear();

        if (request.tallasStock() == null || request.tallasStock().isEmpty()) {
            producto.setStock(request.stock());
            return;
        }

        int stockTotal = 0;
        for (var item : request.tallasStock()) {
            if (item == null || item.talla() == null || item.talla().isBlank()) {
                continue;
            }

            ProductoTalla productoTalla = new ProductoTalla();
            productoTalla.setProducto(producto);
            productoTalla.setTalla(item.talla().trim().toUpperCase());
            productoTalla.setStock(item.stock() == null ? 0 : item.stock());
            producto.getTallasStock().add(productoTalla);
            stockTotal += productoTalla.getStock();
        }

        producto.setStock(stockTotal);
    }

    private Categoria obtenerOCrearCategoria(String nombreCategoria) {
        if (nombreCategoria == null || nombreCategoria.isBlank()) {
            return null;
        }

        return categoriaRepository.findByNombreCategoriaIgnoreCase(nombreCategoria)
                .orElseGet(() -> {
                    Categoria categoria = new Categoria();
                    categoria.setNombreCategoria(nombreCategoria.trim().toUpperCase());
                    return categoriaRepository.save(categoria);
                });
    }

    private Usuario obtenerUsuarioAutenticado(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesion");
        }

        return usuarioRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario autenticado no encontrado"));
    }
}
