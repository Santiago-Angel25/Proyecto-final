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

@Service
public class AdminService {

    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final BannerCarruselRepository bannerCarruselRepository;

    public AdminService(
            UsuarioRepository usuarioRepository,
            ProductoRepository productoRepository,
            PedidoRepository pedidoRepository,
            DetallePedidoRepository detallePedidoRepository,
            BannerCarruselRepository bannerCarruselRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.bannerCarruselRepository = bannerCarruselRepository;
    }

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

    public List<BannerCarrusel> listarBanners() {
        return bannerCarruselRepository.findAll();
    }

    public List<BannerCarrusel> listarBannersActivos() {
        return bannerCarruselRepository.findByActivoTrue();
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public BannerCarrusel crearBanner(BannerCarruselRequest request) {
        BannerCarrusel banner = new BannerCarrusel();
        aplicarBanner(banner, request);
        return bannerCarruselRepository.save(banner);
    }

    public BannerCarrusel actualizarBanner(Long id, BannerCarruselRequest request) {
        BannerCarrusel banner = bannerCarruselRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Banner no encontrado"));
        aplicarBanner(banner, request);
        return bannerCarruselRepository.save(banner);
    }

    public void eliminarBanner(Long id) {
        if (!bannerCarruselRepository.existsById(id)) {
            throw new EntityNotFoundException("Banner no encontrado");
        }
        bannerCarruselRepository.deleteById(id);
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
