package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.NotBlank;

public record EstadoDevolucionRequest(@NotBlank String estado) {
}
