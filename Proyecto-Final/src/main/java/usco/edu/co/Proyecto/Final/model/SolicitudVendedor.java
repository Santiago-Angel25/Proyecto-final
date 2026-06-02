package usco.edu.co.Proyecto.Final.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Data;
import lombok.ToString;

/**
 * Representa la solicitud de un usuario para obtener permisos de vendedor.
 */
@Entity
@Data
public class SolicitudVendedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreTienda;
    private String categoriaTienda;
    private String whatsappTienda;
    private String descripcionTienda;
    private String estado;
    private String observacion;

    @JsonBackReference
    @OneToOne
    @JoinColumn(name = "usuario_id")
    @ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    private Usuario usuario;
}
