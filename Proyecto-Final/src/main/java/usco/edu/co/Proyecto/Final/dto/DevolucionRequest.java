package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DevolucionRequest(
        @NotNull Long detallePedidoId,
        @NotBlank String motivo
) {
}
