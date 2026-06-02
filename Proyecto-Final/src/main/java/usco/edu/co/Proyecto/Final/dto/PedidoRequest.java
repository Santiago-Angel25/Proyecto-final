package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Agrupa los datos de entrega y pago necesarios para crear un pedido.
 */
public record PedidoRequest(
        @Size(max = 500, message = "La direccion no puede superar 500 caracteres")
        String direccionEntrega,

        @Size(max = 60, message = "El metodo de pago no puede superar 60 caracteres")
        String metodoPago,

        @Size(max = 40, message = "La forma de entrega no puede superar 40 caracteres")
        String tipoEntrega,

        BigDecimal costoEnvio
) {
}
