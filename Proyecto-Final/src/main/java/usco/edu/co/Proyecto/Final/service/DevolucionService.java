package usco.edu.co.Proyecto.Final.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.dto.DevolucionRequest;
import usco.edu.co.Proyecto.Final.dto.EstadoDevolucionRequest;
import usco.edu.co.Proyecto.Final.model.DetallePedido;
import usco.edu.co.Proyecto.Final.model.Devolucion;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.DetallePedidoRepository;
import usco.edu.co.Proyecto.Final.repository.DevolucionRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Gestiona las solicitudes de devolucion y sus cambios de estado.
 */
@Service
public class DevolucionService {

    private final DevolucionRepository devolucionRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final AuthUsuarioService authUsuarioService;
    private final AuditoriaService auditoriaService;

    /**
     * Inicializa DevolucionService con las dependencias necesarias para su funcionamiento.
     */
    public DevolucionService(
            DevolucionRepository devolucionRepository,
            DetallePedidoRepository detallePedidoRepository,
            AuthUsuarioService authUsuarioService,
            AuditoriaService auditoriaService
    ) {
        this.devolucionRepository = devolucionRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.authUsuarioService = authUsuarioService;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Registra una solicitud de devolucion para un producto comprado y entregado.
     */
    public Devolucion solicitar(DevolucionRequest request, Authentication authentication) {
        Usuario comprador = authUsuarioService.obtenerUsuario(authentication);
        DetallePedido detalle = detallePedidoRepository.findById(request.detallePedidoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto comprado no encontrado"));

        if (detalle.getPedido() == null || detalle.getPedido().getUsuario() == null
                || !comprador.getId().equals(detalle.getPedido().getUsuario().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes devolver productos de otra compra");
        }

        if (!"ENTREGADO".equalsIgnoreCase(detalle.getPedido().getEstadoEnvio())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo puedes solicitar devolucion cuando el pedido este entregado");
        }

        if (devolucionRepository.existsByDetallePedidoId(detalle.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este producto ya tiene una solicitud de devolucion");
        }

        Devolucion devolucion = new Devolucion();
        devolucion.setDetallePedido(detalle);
        devolucion.setMotivo(request.motivo().trim());
        devolucion.setEstado("SOLICITADA");
        devolucion.setFechaSolicitud(LocalDateTime.now());
        Devolucion guardada = devolucionRepository.save(devolucion);
        auditoriaService.registrar("CREAR", "DEVOLUCION", guardada.getId(), "Solicitud de devolucion creada", comprador);
        return guardada;
    }

    /**
     * Obtiene las solicitudes de devolucion creadas por el comprador autenticado.
     */
    public List<Devolucion> misDevoluciones(Authentication authentication) {
        Usuario comprador = authUsuarioService.obtenerUsuario(authentication);
        return devolucionRepository.findByDetallePedidoPedidoUsuarioIdOrderByFechaSolicitudDesc(comprador.getId());
    }

    /**
     * Obtiene las devoluciones asociadas a productos del vendedor autenticado.
     */
    public List<Devolucion> devolucionesVendedor(Authentication authentication) {
        Usuario vendedor = authUsuarioService.obtenerUsuario(authentication);
        return devolucionRepository.findByVendedorId(vendedor.getId());
    }

    /**
     * Obtiene todas las solicitudes registradas para la gestion administrativa de las devoluciones.
     */
    public List<Devolucion> listarTodas() {
        return devolucionRepository.findAllByOrderByFechaSolicitudDesc();
    }

    /**
     * Actualiza el estado de las devoluciones verificando que pertenezca al vendedor autenticado.
     */
    public Devolucion actualizarEstadoVendedor(Long id, EstadoDevolucionRequest request, Authentication authentication) {
        Usuario vendedor = authUsuarioService.obtenerUsuario(authentication);
        Devolucion devolucion = buscar(id);
        Long vendedorId = devolucion.getDetallePedido().getProducto().getVendedor().getId();
        if (!vendedor.getId().equals(vendedorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes modificar devoluciones de otro vendedor");
        }
        return cambiarEstado(devolucion, request.estado());
    }

    /**
     * Actualiza el estado de las devoluciones desde el panel administrativo.
     */
    public Devolucion actualizarEstadoAdmin(Long id, EstadoDevolucionRequest request) {
        return cambiarEstado(buscar(id), request.estado());
    }

    private Devolucion buscar(Long id) {
        return devolucionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Devolucion no encontrada"));
    }

    private Devolucion cambiarEstado(Devolucion devolucion, String estado) {
        String estadoNormalizado = normalizarEstado(estado);
        validarAvanceEstado(devolucion.getEstado(), estadoNormalizado);
        String estadoAnterior = devolucion.getEstado();
        devolucion.setEstado(estadoNormalizado);
        devolucion.setFechaActualizacion(LocalDateTime.now());
        Devolucion guardada = devolucionRepository.save(devolucion);
        if (!estadoNormalizado.equals(estadoAnterior)) {
            auditoriaService.registrar("CAMBIAR_ESTADO", "DEVOLUCION", guardada.getId(), "Estado: " + estadoAnterior + " -> " + estadoNormalizado);
        }
        return guardada;
    }

    private void validarAvanceEstado(String estadoActual, String estadoNuevo) {
        String actual = normalizarEstado(estadoActual);
        if (actual.equals(estadoNuevo)) {
            return;
        }

        boolean permitido = switch (actual) {
            case "SOLICITADA" -> estadoNuevo.equals("APROBADA") || estadoNuevo.equals("RECHAZADA");
            case "APROBADA" -> estadoNuevo.equals("RECIBIDA");
            case "RECHAZADA", "RECIBIDA" -> false;
            default -> false;
        };

        if (!permitido) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La devolucion no puede volver a un estado anterior");
        }
    }

    private String normalizarEstado(String estado) {
        String value = estado == null ? "" : estado.trim().toUpperCase();
        return switch (value) {
            case "SOLICITADA", "APROBADA", "RECHAZADA", "RECIBIDA" -> value;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de devolucion no valido");
        };
    }
}
