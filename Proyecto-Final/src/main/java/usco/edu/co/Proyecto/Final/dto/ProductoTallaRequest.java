package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Agrupa y valida la talla y el inventario disponible de un producto.
 */
public record ProductoTallaRequest(
        @NotBlank(message = "La talla es obligatoria")
        @Size(max = 20, message = "La talla no puede superar 20 caracteres")
        String talla,

        @NotNull(message = "El stock de la talla es obligatorio")
        @Min(value = 0, message = "El stock de la talla no puede ser negativo")
        Integer stock
) {
}
