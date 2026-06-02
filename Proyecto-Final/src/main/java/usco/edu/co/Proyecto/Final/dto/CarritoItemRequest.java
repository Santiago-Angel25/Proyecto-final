package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Agrupa y valida los datos necesarios para modificar un producto del carrito.
 */
public record CarritoItemRequest(
        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor que cero")
        Integer cantidad,

        String talla
) {
}
