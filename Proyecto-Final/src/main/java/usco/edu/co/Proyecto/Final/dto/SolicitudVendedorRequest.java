package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Agrupa y valida los datos comerciales enviados por un aspirante a vendedor.
 */
public record SolicitudVendedorRequest(
        @NotBlank(message = "El nombre de la tienda es obligatorio")
        @Size(min = 3, max = 80, message = "El nombre de la tienda debe tener entre 3 y 80 caracteres")
        String nombreTienda,

        @NotBlank(message = "La categoria de la tienda es obligatoria")
        @Size(max = 60, message = "La categoria no puede superar 60 caracteres")
        String categoriaTienda,

        @NotBlank(message = "El WhatsApp es obligatorio")
        @Pattern(regexp = "^[0-9]{10}$", message = "El WhatsApp debe tener 10 digitos")
        String whatsappTienda,

        @NotBlank(message = "La descripcion de la tienda es obligatoria")
        @Size(min = 10, max = 300, message = "La descripcion debe tener entre 10 y 300 caracteres")
        String descripcionTienda
) {
}
