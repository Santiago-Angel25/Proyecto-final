package usco.edu.co.Proyecto.Final.service;

import org.springframework.stereotype.Service;
import jakarta.persistence.EntityNotFoundException;
import usco.edu.co.Proyecto.Final.dto.BannerCarruselRequest;
import usco.edu.co.Proyecto.Final.model.BannerCarrusel;
import usco.edu.co.Proyecto.Final.model.Producto;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.BannerCarruselRepository;
import usco.edu.co.Proyecto.Final.repository.DetallePedidoRepository;
import usco.edu.co.Proyecto.Final.repository.PedidoRepository;
import usco.edu.co.Proyecto.Final.repository.ProductoRepository;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;

import java.util.List;
import java.util.Map;
import java.util.Arrays;

/**
 * Reune las consultas y operaciones disponibles para la administracion de la tienda.
 */
@Service
public class AdminService {

    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final BannerCarruselRepository bannerCarruselRepository;
    private final AuditoriaService auditoriaService;

    /**
     * Inicializa AdminService con las dependencias necesarias para su funcionamiento.
     */
    public AdminService(
            UsuarioRepository usuarioRepository,
            ProductoRepository productoRepository,
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            BannerCarruselRepository bannerCarruselRepository,
            AuditoriaService auditoriaService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.bannerCarruselRepository = bannerCarruselRepository;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Obtiene las estadisticas principales de la administracion de la tienda.
     */
    public Map<String, Object> estadisticas() {
        return Map.of(
                "usuarios", usuarioRepository.count(),
                "productos", productoRepository.count(),
                "pedidos", pedidoRepository.count(),
                "totalVentas", pedidoRepository.totalVentas(),
                "productosMasVendidos", convertirFilas(detallePedidoRepository.productosMasVendidos()),
                "ventasPorVendedor", convertirFilas(detallePedidoRepository.ventasPorVendedor())
        );
    }

    /**
     * Obtiene todos los banners para que el administrador pueda gestionarlos.
     */
    public List<BannerCarrusel> listarBanners() {
        return bannerCarruselRepository.findAll();
    }

    /**
     * Obtiene los banners activos que deben mostrarse en la pagina principal.
     */
    public List<BannerCarrusel> listarBannersActivos() {
        return bannerCarruselRepository.findByActivoTrue();
    }

    /**
     * Obtiene la lista de usuarios registrados en la aplicacion.
     */
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    /**
     * Obtiene la lista completa de productos para su supervision administrativa.
     */
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    /**
     * Crea un nuevo banner para el carrusel de la pagina principal.
     */
    public BannerCarrusel crearBanner(BannerCarruselRequest request) {
        BannerCarrusel banner = new BannerCarrusel();
        aplicarBanner(banner, request);
        BannerCarrusel guardado = bannerCarruselRepository.save(banner);
        auditoriaService.registrar("CREAR", "BANNER_CARRUSEL", guardado.getId(), "Banner creado");
        return guardado;
    }

    /**
     * Actualiza la informacion de un banner existente.
     */
    public BannerCarrusel actualizarBanner(Long id, BannerCarruselRequest request) {
        BannerCarrusel banner = bannerCarruselRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Banner no encontrado"));
        aplicarBanner(banner, request);
        BannerCarrusel guardado = bannerCarruselRepository.save(banner);
        auditoriaService.registrar("ACTUALIZAR", "BANNER_CARRUSEL", guardado.getId(), "Banner actualizado");
        return guardado;
    }

    /**
     * Elimina un banner del carrusel.
     */
    public void eliminarBanner(Long id) {
        if (!bannerCarruselRepository.existsById(id)) {
            throw new EntityNotFoundException("Banner no encontrado");
        }
        bannerCarruselRepository.deleteById(id);
        auditoriaService.registrar("ELIMINAR", "BANNER_CARRUSEL", id, "Banner eliminado");
    }

    private void aplicarBanner(BannerCarrusel banner, BannerCarruselRequest request) {
        banner.setTitulo(request.titulo() == null ? "" : request.titulo().trim());
        banner.setImagenUrl(request.imagenUrl().trim());
        banner.setEnlace(request.enlace() == null ? "" : request.enlace().trim());
        banner.setTextoBoton(request.textoBoton() == null || request.textoBoton().isBlank() ? "Comprar ahora" : request.textoBoton().trim());
        banner.setActivo(request.activo() == null || request.activo());
    }

    private List<List<Object>> convertirFilas(List<Object[]> filas) {
        return filas.stream()
                .map(Arrays::asList)
                .toList();
    }
}
