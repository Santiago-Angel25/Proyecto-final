package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.Size;

public record RechazarSolicitudRequest(
        @Size(max = 300, message = "La observacion no puede superar 300 caracteres")
        String observacion
) {
}
