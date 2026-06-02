package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Agrupa y valida los datos necesarios para publicar un comentario.
 */
public record ComentarioRequest(
        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @NotBlank(message = "El comentario es obligatorio")
        @Size(min = 3, max = 500, message = "El comentario debe tener entre 3 y 500 caracteres")
        String comentario,

        @NotNull(message = "La calificacion es obligatoria")
        @Min(value = 1, message = "La calificacion minima es 1")
        @Max(value = 5, message = "La calificacion maxima es 5")
        Integer calificacion
) {
}
