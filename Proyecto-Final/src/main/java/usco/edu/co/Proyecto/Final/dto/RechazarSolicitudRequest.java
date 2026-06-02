package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.Size;

/**
 * Agrupa la observacion administrativa utilizada al rechazar una solicitud.
 */
public record RechazarSolicitudRequest(
        @Size(max = 300, message = "La observacion no puede superar 300 caracteres")
        String observacion
) {
}
