package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Agrupa y valida los datos necesarios para crear o editar un banner.
 */
public record BannerCarruselRequest(
        @Size(max = 150, message = "El titulo no puede superar 150 caracteres")
        String titulo,

        @NotBlank(message = "La imagen es obligatoria")
        @Pattern(regexp = "^https?://.+|^/.+", message = "La imagen debe ser URL publica o ruta local")
        String imagenUrl,

        String enlace,
        @Size(max = 80, message = "El texto del boton no puede superar 80 caracteres")
        String textoBoton,
        Boolean activo
) {
}
