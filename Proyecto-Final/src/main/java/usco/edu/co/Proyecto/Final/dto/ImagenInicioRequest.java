package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Agrupa y valida los datos necesarios para editar una imagen de inicio.
 */
public record ImagenInicioRequest(
        String titulo,

        @NotBlank(message = "La imagen es obligatoria")
        @Pattern(regexp = "^https?://.+|^/.+", message = "La imagen debe ser una URL publica o una ruta local")
        String imagenUrl
) {
}
