package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Agrupa y valida el nuevo estado de envio asignado a un pedido.
 */
public record EstadoEnvioRequest(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "PREPARANDO|EN_CAMINO|ENTREGADO", message = "Estado de envio no valido")
        String estadoEnvio
) {
}
