package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Agrupa y valida los datos necesarios para solicitar una devolucion.
 */
public record DevolucionRequest(
        @NotNull Long detallePedidoId,
        @NotBlank String motivo
) {
}
