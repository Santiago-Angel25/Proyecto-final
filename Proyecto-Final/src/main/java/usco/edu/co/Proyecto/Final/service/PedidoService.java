package usco.edu.co.Proyecto.Final.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.model.Carrito;
import usco.edu.co.Proyecto.Final.model.DetallePedido;
import usco.edu.co.Proyecto.Final.model.Pedido;
import usco.edu.co.Proyecto.Final.model.Producto;
import usco.edu.co.Proyecto.Final.model.ProductoTalla;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.dto.PedidoRequest;
import usco.edu.co.Proyecto.Final.dto.EstadoEnvioRequest;
import usco.edu.co.Proyecto.Final.repository.CarritoRepository;
import usco.edu.co.Proyecto.Final.repository.PedidoRepository;
import usco.edu.co.Proyecto.Final.repository.ProductoRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CarritoRepository carritoRepository;
    private final ProductoRepository productoRepository;
    private final AuthUsuarioService authUsuarioService;

    public PedidoService(
            PedidoRepository pedidoRepository,
            CarritoRepository carritoRepository,
            ProductoRepository productoRepository,
            AuthUsuarioService authUsuarioService
    ) {
        this.pedidoRepository = pedidoRepository;
        this.carritoRepository = carritoRepository;
        this.productoRepository = productoRepository;
        this.authUsuarioService = authUsuarioService;
    }

    @Transactional
    public Pedido crearDesdeCarrito(PedidoRequest request, Authentication authentication) {
        Usuario usuario = authUsuarioService.obtenerUsuario(authentication);
        Carrito carrito = carritoRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "El carrito esta vacio"));

        if (carrito.getDetalles().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El carrito esta vacio");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        BigDecimal subtotalProductos = BigDecimal.ZERO;

        for (var item : carrito.getDetalles()) {
            Producto producto = item.getProducto();
            String talla = normalizarTalla(item.getTalla());
            int stockDisponible = stockDisponible(producto, talla);
            if (stockDisponible < item.getCantidad()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente para " + producto.getNombreProducto() + ". Disponible: " + stockDisponible);
            }

            if (producto.getVendedor() != null && producto.getVendedor().getId().equals(usuario.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes comprar tu propio producto");
            }

            descontarStock(producto, talla, item.getCantidad());
            productoRepository.save(producto);

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setTalla(talla);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad())));
            pedido.getDetalles().add(detalle);
            subtotalProductos = subtotalProductos.add(detalle.getSubtotal());
        }

        BigDecimal costoEnvio = request == null || request.costoEnvio() == null ? BigDecimal.ZERO : request.costoEnvio();
        pedido.setSubtotalProductos(subtotalProductos);
        pedido.setCostoEnvio(costoEnvio);
        pedido.setTotal(subtotalProductos.add(costoEnvio));
        pedido.setDireccionEntrega(request == null || request.direccionEntrega() == null ? "" : request.direccionEntrega().trim());
        pedido.setMetodoPago(request == null || request.metodoPago() == null ? "PSE" : request.metodoPago().trim());
        pedido.setTipoEntrega(request == null || request.tipoEntrega() == null ? "DOMICILIO" : request.tipoEntrega().trim().toUpperCase());
        pedido.setEstado("PAGADO");
        pedido.setEstadoEnvio("PREPARANDO");
        LocalDateTime ahora = LocalDateTime.now();
        pedido.setFechaPago(ahora);
        pedido.setFechaPreparando(ahora);
        Pedido pedidoGuardado = pedidoRepository.save(pedido);
        carrito.getDetalles().clear();
        carritoRepository.save(carrito);
        return pedidoGuardado;
    }

    public List<Pedido> misPedidos(Authentication authentication) {
        Usuario usuario = authUsuarioService.obtenerUsuario(authentication);
        return pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuario.getId());
    }

    public List<Pedido> pedidosVendedor(Authentication authentication) {
        Usuario vendedor = authUsuarioService.obtenerUsuario(authentication);
        return pedidoRepository.findPedidosPorVendedor(vendedor.getId());
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc();
    }

    public Pedido actualizarEstadoEnvioVendedor(Long pedidoId, EstadoEnvioRequest request, Authentication authentication) {
        Usuario vendedor = authUsuarioService.obtenerUsuario(authentication);
        Pedido pedido = buscarPedido(pedidoId);
        boolean perteneceAlVendedor = pedido.getDetalles().stream()
                .anyMatch(detalle -> detalle.getProducto().getVendedor() != null
                        && detalle.getProducto().getVendedor().getId().equals(vendedor.getId()));

        if (!perteneceAlVendedor) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes modificar pedidos de otros vendedores");
        }

        validarAvanceEstadoVendedor(pedido, request.estadoEnvio());
        return actualizarEstadoPedido(pedido, request.estadoEnvio());
    }

    public Pedido actualizarEstadoEnvioAdmin(Long pedidoId, EstadoEnvioRequest request) {
        return actualizarEstadoPedido(buscarPedido(pedidoId), request.estadoEnvio());
    }

    private Pedido buscarPedido(Long pedidoId) {
        return pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
    }

    private void validarAvanceEstadoVendedor(Pedido pedido, String estadoNuevo) {
        int actual = ordenEstadoEnvio(pedido.getEstadoEnvio());
        int nuevo = ordenEstadoEnvio(estadoNuevo);
        if (nuevo < actual) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No puedes regresar un pedido a un estado anterior");
        }
    }

    private int ordenEstadoEnvio(String estado) {
        return switch (estado == null ? "PREPARANDO" : estado.trim().toUpperCase()) {
            case "PREPARANDO" -> 0;
            case "EN_CAMINO" -> 1;
            case "ENTREGADO" -> 2;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de envio no valido");
        };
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

    private void descontarStock(Producto producto, String talla, Integer cantidad) {
        String tallaNormalizada = normalizarTalla(talla);
        if (!tallaNormalizada.isBlank() && producto.getTallasStock() != null) {
            ProductoTalla productoTalla = producto.getTallasStock().stream()
                    .filter(item -> normalizarTalla(item.getTalla()).equals(tallaNormalizada))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "La talla seleccionada ya no esta disponible"));
            productoTalla.setStock(Math.max(0, (productoTalla.getStock() == null ? 0 : productoTalla.getStock()) - cantidad));
            int stockTotal = producto.getTallasStock().stream()
                    .mapToInt(item -> item.getStock() == null ? 0 : item.getStock())
                    .sum();
            producto.setStock(stockTotal);
            return;
        }
        producto.setStock(Math.max(0, (producto.getStock() == null ? 0 : producto.getStock()) - cantidad));
    }

    private String normalizarTalla(String talla) {
        return talla == null ? "" : talla.trim().toUpperCase();
    }

    private Pedido actualizarEstadoPedido(Pedido pedido, String estadoEnvio) {
        String estadoNormalizado = estadoEnvio == null ? "PREPARANDO" : estadoEnvio.trim().toUpperCase();
        if (estadoNormalizado.equals(pedido.getEstadoEnvio())) {
            return pedido;
        }

        pedido.setEstadoEnvio(estadoNormalizado);
        LocalDateTime ahora = LocalDateTime.now();
        if ("PREPARANDO".equals(estadoNormalizado) && pedido.getFechaPreparando() == null) {
            pedido.setFechaPreparando(ahora);
        }
        if ("EN_CAMINO".equals(estadoNormalizado) && pedido.getFechaEnCamino() == null) {
            pedido.setFechaEnCamino(ahora);
        }
        if ("ENTREGADO".equals(estadoNormalizado)) {
            pedido.setEstado("ENTREGADO");
            if (pedido.getFechaEntregado() == null) {
                pedido.setFechaEntregado(ahora);
            }
        }
        return pedidoRepository.save(pedido);
    }
}
