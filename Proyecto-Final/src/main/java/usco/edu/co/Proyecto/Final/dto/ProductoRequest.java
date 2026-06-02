package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * Agrupa y valida los datos necesarios para crear o editar un producto.
 */
public record ProductoRequest(
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(min = 3, max = 150, message = "El nombre debe tener entre 3 y 150 caracteres")
        String nombreProducto,

        @NotBlank(message = "La descripcion es obligatoria")
        @Size(min = 10, max = 600, message = "La descripcion debe tener entre 10 y 600 caracteres")
        String descripcion,

        @Size(max = 600, message = "La tecnologia no puede superar 600 caracteres")
        String tecnologia,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "1000", message = "El precio minimo es 1000")
        BigDecimal precio,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        @Size(max = 100, message = "La categoria no puede superar 100 caracteres")
        String categoria,

        @Pattern(regexp = "^$|^https?://.+|^/.+", message = "La imagen debe ser una URL valida o una ruta local")
        String imagenUrl,

        String imagenesUrl,

        List<@Valid ProductoTallaRequest> tallasStock
) {
}
