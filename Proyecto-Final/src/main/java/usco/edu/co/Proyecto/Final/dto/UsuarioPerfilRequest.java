package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.Size;

public record UsuarioPerfilRequest(
        @Size(max = 100) String nombre,
        @Size(max = 100) String apellido,
        @Size(max = 20) String telefono,
        @Size(max = 500) String fotoPerfilUrl,
        @Size(max = 500) String fotoTiendaUrl
) {
}
