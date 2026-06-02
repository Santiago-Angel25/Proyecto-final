package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Agrupa y valida el nuevo estado asignado a una devolucion.
 */
public record EstadoDevolucionRequest(@NotBlank String estado) {
}
