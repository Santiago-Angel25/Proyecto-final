package usco.edu.co.Proyecto.Final.service;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.design.JRDesignBand;
import net.sf.jasperreports.engine.design.JRDesignExpression;
import net.sf.jasperreports.engine.design.JRDesignField;
import net.sf.jasperreports.engine.design.JRDesignSection;
import net.sf.jasperreports.engine.design.JRDesignStaticText;
import net.sf.jasperreports.engine.design.JRDesignStyle;
import net.sf.jasperreports.engine.design.JRDesignTextField;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.type.HorizontalTextAlignEnum;
import net.sf.jasperreports.engine.type.ModeEnum;
import net.sf.jasperreports.engine.type.VerticalTextAlignEnum;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.model.DetallePedido;
import usco.edu.co.Proyecto.Final.model.Pedido;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.PedidoRepository;

import java.awt.Color;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Genera facturas y reportes PDF para compradores, vendedores y administradores.
 */
@Service
public class ReporteService {

    private static final DateTimeFormatter FECHA_FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-CO"));

    private final PedidoRepository pedidoRepository;
    private final AuthUsuarioService authUsuarioService;

    /**
     * Inicializa ReporteService con las dependencias necesarias para su funcionamiento.
     */
    public ReporteService(PedidoRepository pedidoRepository, AuthUsuarioService authUsuarioService) {
        this.pedidoRepository = pedidoRepository;
        this.authUsuarioService = authUsuarioService;
    }

    /**
     * Genera el reporte PDF con todos los pedidos para el administrador.
     */
    public byte[] generarReporteAdminPedidos() {
        List<Pedido> pedidos = pedidoRepository.findAllByOrderByFechaPedidoDesc();
        List<Map<String, ?>> filas = new ArrayList<>();
        filas.addAll(pedidos.stream().map(this::filaPedidoAdmin).toList());

        BigDecimal total = pedidos.stream()
                .map(Pedido::getTotal)
                .filter(valor -> valor != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, String> columnas = new LinkedHashMap<>();
        columnas.put("pedido", "Pedido");
        columnas.put("fecha", "Fecha");
        columnas.put("comprador", "Comprador");
        columnas.put("estado", "Estado");
        columnas.put("productos", "Productos");
        columnas.put("total", "Total");

        String subtitulo = "Pedidos: " + pedidos.size() + " | Total vendido: " + moneda(total);
        return generarPdf("Reporte administrativo de pedidos", subtitulo, columnas, filas);
    }

    /**
     * Genera el reporte PDF de ventas correspondiente al vendedor autenticado.
     */
    public byte[] generarReporteVendedorPedidos(Authentication authentication) {
        Usuario vendedor = authUsuarioService.obtenerUsuario(authentication);
        List<Pedido> pedidos = pedidoRepository.findPedidosPorVendedor(vendedor.getId());
        List<Map<String, ?>> filas = new ArrayList<>();
        BigDecimal totalVendedor = BigDecimal.ZERO;

        for (Pedido pedido : pedidos) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                if (detalle.getProducto() == null
                        || detalle.getProducto().getVendedor() == null
                        || !vendedor.getId().equals(detalle.getProducto().getVendedor().getId())) {
                    continue;
                }
                filas.add(filaDetalleVendedor(pedido, detalle));
                if (detalle.getSubtotal() != null) {
                    totalVendedor = totalVendedor.add(detalle.getSubtotal());
                }
            }
        }

        Map<String, String> columnas = new LinkedHashMap<>();
        columnas.put("pedido", "Pedido");
        columnas.put("fecha", "Fecha");
        columnas.put("comprador", "Comprador");
        columnas.put("producto", "Producto");
        columnas.put("cantidad", "Cant.");
        columnas.put("talla", "Talla");
        columnas.put("estado", "Estado");
        columnas.put("subtotal", "Subtotal");

        String titulo = "Reporte de ventas del vendedor";
        String subtitulo = vendedor.getNombre() + " " + vendedor.getApellido() + " | Items vendidos: " + filas.size() + " | Total: " + moneda(totalVendedor);
        return generarPdf(titulo, subtitulo, columnas, filas);
    }

    /**
     * Genera la factura PDF de un pedido cuando el usuario tiene permiso para consultarlo.
     */
    public byte[] generarFacturaPedido(Long pedidoId, Authentication authentication) {
        Usuario usuario = authUsuarioService.obtenerUsuario(authentication);
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));
        validarAccesoFactura(pedido, usuario);

        List<Map<String, ?>> filas = new ArrayList<>();
        filas.addAll(pedido.getDetalles().stream().map(this::filaFactura).toList());

        Map<String, String> columnas = new LinkedHashMap<>();
        columnas.put("producto", "Producto");
        columnas.put("cantidad", "Cant.");
        columnas.put("talla", "Talla");
        columnas.put("unitario", "Precio unit.");
        columnas.put("subtotal", "Subtotal");

        String comprador = nombreUsuario(pedido.getUsuario());
        String subtitulo = "Comprador: " + comprador
                + " | Pago: " + textoSeguro(pedido.getMetodoPago())
                + " | Fecha: " + fecha(pedido.getFechaPedido())
                + " | Total pagado: " + moneda(pedido.getTotal());

        String direccion = "Entrega: " + textoSeguro(pedido.getDireccionEntrega())
                + " | Envio: " + moneda(pedido.getCostoEnvio());

        return generarPdf("Factura #" + pedido.getId(), subtitulo + "\n" + direccion, columnas, filas);
    }

    private Map<String, Object> filaPedidoAdmin(Pedido pedido) {
        Map<String, Object> fila = new HashMap<>();
        fila.put("pedido", "#" + pedido.getId());
        fila.put("fecha", fecha(pedido.getFechaPedido()));
        fila.put("comprador", nombreUsuario(pedido.getUsuario()));
        fila.put("estado", estado(pedido.getEstadoEnvio()));
        fila.put("productos", resumenProductos(pedido));
        fila.put("total", moneda(pedido.getTotal()));
        return fila;
    }

    private Map<String, Object> filaDetalleVendedor(Pedido pedido, DetallePedido detalle) {
        Map<String, Object> fila = new HashMap<>();
        fila.put("pedido", "#" + pedido.getId());
        fila.put("fecha", fecha(pedido.getFechaPedido()));
        fila.put("comprador", nombreUsuario(pedido.getUsuario()));
        fila.put("producto", detalle.getProducto() == null ? "Producto" : detalle.getProducto().getNombreProducto());
        fila.put("cantidad", String.valueOf(detalle.getCantidad() == null ? 0 : detalle.getCantidad()));
        fila.put("talla", detalle.getTalla() == null || detalle.getTalla().isBlank() ? "N/A" : detalle.getTalla());
        fila.put("estado", estado(pedido.getEstadoEnvio()));
        fila.put("subtotal", moneda(detalle.getSubtotal()));
        return fila;
    }

    private Map<String, Object> filaFactura(DetallePedido detalle) {
        Map<String, Object> fila = new HashMap<>();
        fila.put("producto", detalle.getProducto() == null ? "Producto" : detalle.getProducto().getNombreProducto());
        fila.put("cantidad", String.valueOf(detalle.getCantidad() == null ? 0 : detalle.getCantidad()));
        fila.put("talla", detalle.getTalla() == null || detalle.getTalla().isBlank() ? "N/A" : detalle.getTalla());
        fila.put("unitario", moneda(detalle.getPrecioUnitario()));
        fila.put("subtotal", moneda(detalle.getSubtotal()));
        return fila;
    }

    private byte[] generarPdf(String titulo, String subtitulo, Map<String, String> columnas, Collection<Map<String, ?>> filas) {
        try {
            JasperDesign design = crearDiseno(titulo, subtitulo, columnas);
            JasperPrint print = JasperFillManager.fillReport(
                    JasperCompileManager.compileReport(design),
                    new HashMap<>(),
                    new JRMapCollectionDataSource(filas)
            );
            return JasperExportManager.exportReportToPdf(print);
        } catch (JRException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo generar el reporte PDF", ex);
        }
    }

    private JasperDesign crearDiseno(String titulo, String subtitulo, Map<String, String> columnas) throws JRException {
        JasperDesign design = new JasperDesign();
        design.setName("reporte_ecommerce_deportivo");
        design.setPageWidth(842);
        design.setPageHeight(595);
        design.setOrientation(net.sf.jasperreports.engine.type.OrientationEnum.LANDSCAPE);
        design.setColumnWidth(782);
        design.setLeftMargin(30);
        design.setRightMargin(30);
        design.setTopMargin(24);
        design.setBottomMargin(24);

        JRDesignStyle base = new JRDesignStyle();
        base.setName("Base");
        base.setDefault(true);
        base.setFontName("SansSerif");
        base.setFontSize(9f);
        design.addStyle(base);

        for (String fieldName : columnas.keySet()) {
            JRDesignField field = new JRDesignField();
            field.setName(fieldName);
            field.setValueClass(String.class);
            design.addField(field);
        }

        design.setTitle(crearTitulo(titulo, subtitulo));
        design.setColumnHeader(crearCabecera(columnas));
        ((JRDesignSection) design.getDetailSection()).addBand(crearDetalle(columnas));
        design.setPageFooter(crearPiePagina());
        return design;
    }

    private JRDesignBand crearTitulo(String titulo, String subtitulo) {
        JRDesignBand band = new JRDesignBand();
        band.setHeight(78);
        band.addElement(textoEstatico(titulo, 0, 0, 782, 28, 18f, true, new Color(15, 23, 42), null));
        band.addElement(textoEstatico(subtitulo, 0, 34, 782, 20, 10f, false, new Color(75, 85, 99), null));
        band.addElement(textoEstatico("Generado: " + fecha(LocalDateTime.now()), 0, 56, 782, 16, 8f, false, new Color(107, 114, 128), null));
        return band;
    }

    private JRDesignBand crearCabecera(Map<String, String> columnas) {
        JRDesignBand band = new JRDesignBand();
        band.setHeight(28);
        int x = 0;
        int[] anchos = anchosColumnas(columnas.size());
        int index = 0;
        for (String titulo : columnas.values()) {
            band.addElement(textoEstatico(titulo, x, 0, anchos[index], 24, 9f, true, Color.WHITE, new Color(15, 23, 42)));
            x += anchos[index++];
        }
        return band;
    }

    private JRDesignBand crearDetalle(Map<String, String> columnas) {
        JRDesignBand band = new JRDesignBand();
        band.setHeight(24);
        int x = 0;
        int[] anchos = anchosColumnas(columnas.size());
        int index = 0;
        for (String fieldName : columnas.keySet()) {
            band.addElement(campoTexto(fieldName, x, 0, anchos[index], 22));
            x += anchos[index++];
        }
        return band;
    }

    private JRDesignBand crearPiePagina() {
        JRDesignBand band = new JRDesignBand();
        band.setHeight(22);
        JRDesignTextField pagina = new JRDesignTextField();
        pagina.setX(660);
        pagina.setY(2);
        pagina.setWidth(120);
        pagina.setHeight(16);
        pagina.setHorizontalTextAlign(HorizontalTextAlignEnum.RIGHT);
        pagina.setFontSize(8f);
        pagina.setExpression(new JRDesignExpression("\"Pagina \" + $V{PAGE_NUMBER}"));
        band.addElement(pagina);
        return band;
    }

    private JRDesignStaticText textoEstatico(String value, int x, int y, int width, int height, float size, boolean bold, Color color, Color background) {
        JRDesignStaticText text = new JRDesignStaticText();
        text.setText(value);
        text.setX(x);
        text.setY(y);
        text.setWidth(width);
        text.setHeight(height);
        text.setFontSize(size);
        text.setBold(bold);
        text.setForecolor(color);
        text.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);
        if (background != null) {
            text.setMode(ModeEnum.OPAQUE);
            text.setBackcolor(background);
        }
        return text;
    }

    private JRDesignTextField campoTexto(String fieldName, int x, int y, int width, int height) {
        JRDesignTextField field = new JRDesignTextField();
        field.setX(x);
        field.setY(y);
        field.setWidth(width);
        field.setHeight(height);
        field.setFontSize(8f);
        field.setStretchWithOverflow(true);
        field.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);
        field.setExpression(new JRDesignExpression("$F{" + fieldName + "}"));
        return field;
    }

    private int[] anchosColumnas(int cantidad) {
        if (cantidad == 8) {
            return new int[]{58, 96, 138, 178, 45, 55, 90, 122};
        }
        if (cantidad == 6) {
            return new int[]{58, 100, 160, 95, 245, 124};
        }
        if (cantidad == 5) {
            return new int[]{330, 70, 70, 150, 162};
        }
        int ancho = 782 / cantidad;
        int[] anchos = new int[cantidad];
        for (int i = 0; i < cantidad; i++) {
            anchos[i] = ancho;
        }
        return anchos;
    }

    private String resumenProductos(Pedido pedido) {
        if (pedido.getDetalles() == null || pedido.getDetalles().isEmpty()) {
            return "Sin productos";
        }
        return pedido.getDetalles().stream()
                .map(detalle -> {
                    String nombre = detalle.getProducto() == null ? "Producto" : detalle.getProducto().getNombreProducto();
                    return nombre + " x " + (detalle.getCantidad() == null ? 0 : detalle.getCantidad());
                })
                .reduce((a, b) -> a + ", " + b)
                .orElse("Sin productos");
    }

    private String nombreUsuario(Usuario usuario) {
        if (usuario == null) {
            return "Sin usuario";
        }
        String nombre = ((usuario.getNombre() == null ? "" : usuario.getNombre()) + " " + (usuario.getApellido() == null ? "" : usuario.getApellido())).trim();
        return nombre.isBlank() ? usuario.getCorreo() : nombre;
    }

    private String fecha(LocalDateTime fecha) {
        return fecha == null ? "N/A" : fecha.format(FECHA_FORMATO);
    }

    private String estado(String estado) {
        return estado == null ? "N/A" : estado.replace("_", " ");
    }

    private String moneda(BigDecimal value) {
        return "$ " + String.format(Locale.forLanguageTag("es-CO"), "%,.0f", value == null ? BigDecimal.ZERO : value);
    }

    private void validarAccesoFactura(Pedido pedido, Usuario usuario) {
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesion");
        }
        String rol = usuario.getRol() == null ? "" : usuario.getRol().toUpperCase();
        boolean esComprador = pedido.getUsuario() != null && usuario.getId().equals(pedido.getUsuario().getId());
        boolean esAdmin = rol.contains("ADMIN");
        boolean esVendedorDelPedido = pedido.getDetalles() != null && pedido.getDetalles().stream()
                .anyMatch(detalle -> detalle.getProducto() != null
                        && detalle.getProducto().getVendedor() != null
                        && usuario.getId().equals(detalle.getProducto().getVendedor().getId()));
        if (!esComprador && !esAdmin && !esVendedorDelPedido) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes descargar esta factura");
        }
    }

    private String textoSeguro(String value) {
        return value == null || value.isBlank() ? "N/A" : value;
    }
}
