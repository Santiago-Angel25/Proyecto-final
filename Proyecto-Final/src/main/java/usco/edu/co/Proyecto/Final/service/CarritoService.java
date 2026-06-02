package usco.edu.co.Proyecto.Final.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.dto.CarritoItemRequest;
import usco.edu.co.Proyecto.Final.model.Carrito;
import usco.edu.co.Proyecto.Final.model.CarritoDetalle;
import usco.edu.co.Proyecto.Final.model.Producto;
import usco.edu.co.Proyecto.Final.model.ProductoTalla;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.CarritoRepository;
import usco.edu.co.Proyecto.Final.repository.ProductoRepository;

/**
 * Gestiona los productos, cantidades y eliminaciones del carrito de compras.
 */
@Service
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final AuthUsuarioService authUsuarioService;

    /**
     * Inicializa CarritoService con las dependencias necesarias para su funcionamiento.
     */
    public CarritoService(
            CarritoRepository carritoRepository,
            ProductoRepository productoRepository,
            AuthUsuarioService authUsuarioService
    ) {
        this.carritoRepository = carritoRepository;
        this.productoRepository = productoRepository;
        this.authUsuarioService = authUsuarioService;
    }

    /**
     * Obtiene el carrito de compras del usuario autenticado y lo crea si todavia no existe.
     */
    @Transactional(readOnly = true)
    public Carrito ver(Authentication authentication) {
        return obtenerOCrearCarrito(authUsuarioService.obtenerUsuario(authentication));
    }

    /**
     * Agrega el elemento solicitado a el carrito de compras del usuario autenticado.
     */
    @Transactional
    public Carrito agregar(CarritoItemRequest request, Authentication authentication) {
        Usuario usuario = authUsuarioService.obtenerUsuario(authentication);
        Carrito carrito = obtenerOCrearCarrito(usuario);
        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

        if (!Boolean.TRUE.equals(producto.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Producto no disponible");
        }

        if (producto.getVendedor() != null && producto.getVendedor().getId().equals(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes comprar tu propio producto");
        }

        String talla = normalizarTalla(request.talla());
        CarritoDetalle detalle = carrito.getDetalles().stream()
                .filter(item -> item.getProducto().getId().equals(producto.getId()) && normalizarTalla(item.getTalla()).equals(talla))
                .findFirst()
                .orElseGet(() -> {
                    CarritoDetalle nuevo = new CarritoDetalle();
                    nuevo.setCarrito(carrito);
                    nuevo.setProducto(producto);
                    nuevo.setTalla(talla);
                    nuevo.setCantidad(0);
                    carrito.getDetalles().add(nuevo);
                    return nuevo;
                });

        int nuevaCantidad = detalle.getCantidad() + request.cantidad();
        int stockDisponible = stockDisponible(producto, talla);
        if (stockDisponible < nuevaCantidad) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente. Disponible: " + stockDisponible);
        }

        detalle.setCantidad(nuevaCantidad);
        return carritoRepository.save(carrito);
    }

    /**
     * Actualiza la informacion del carrito de compras segun los datos recibidos.
     */
    @Transactional
    public Carrito actualizarCantidad(Long productoId, CarritoItemRequest request, Authentication authentication) {
        Carrito carrito = ver(authentication);
        String talla = normalizarTalla(request.talla());
        CarritoDetalle detalle = carrito.getDetalles().stream()
                .filter(item -> item.getProducto().getId().equals(productoId) && normalizarTalla(item.getTalla()).equals(talla))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no esta en el carrito"));

        int stockDisponible = stockDisponible(detalle.getProducto(), detalle.getTalla());
        if (stockDisponible < request.cantidad()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente. Disponible: " + stockDisponible);
        }

        if (detalle.getProducto().getVendedor() != null && detalle.getProducto().getVendedor().getId().equals(carrito.getUsuario().getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes comprar tu propio producto");
        }

        detalle.setCantidad(request.cantidad());
        return carritoRepository.save(carrito);
    }

    /**
     * Elimina el elemento solicitado de el carrito de compras del usuario autenticado.
     */
    @Transactional
    public Carrito quitar(Long productoId, Authentication authentication) {
        Carrito carrito = ver(authentication);
        carrito.getDetalles().removeIf(detalle -> detalle.getProducto().getId().equals(productoId));
        return carritoRepository.save(carrito);
    }

    /**
     * Elimina todos los productos almacenados en el carrito del usuario autenticado.
     */
    @Transactional
    public void vaciar(Authentication authentication) {
        Carrito carrito = ver(authentication);
        carrito.getDetalles().clear();
        carritoRepository.save(carrito);
    }

    private Carrito obtenerOCrearCarrito(Usuario usuario) {
        return carritoRepository.findByUsuarioId(usuario.getId()).orElseGet(() -> {
            Carrito carrito = new Carrito();
            carrito.setUsuario(usuario);
            return carritoRepository.save(carrito);
        });
    }

    private int stockDisponible(Producto producto, String talla) {
        String tallaNormalizada = normalizarTalla(talla);
        if (!tallaNormalizada.isBlank() && producto.getTallasStock() != null) {
            return producto.getTallasStock().stream()
                    .filter(item -> normalizarTalla(item.getTalla()).equals(tallaNormalizada))
                    .findFirst()
                    .map(item -> item.getStock() == null ? 0 : item.getStock())
                    .orElse(0);
        }
        int stock = producto.getStock() == null ? 0 : producto.getStock();
        int stockTallas = producto.getTallasStock() == null ? 0 : producto.getTallasStock().stream()
                .mapToInt(item -> item.getStock() == null ? 0 : item.getStock())
                .sum();
        return Math.max(stock, stockTallas);
    }

    private String normalizarTalla(String talla) {
        return talla == null ? "" : talla.trim().toUpperCase();
    }
}
