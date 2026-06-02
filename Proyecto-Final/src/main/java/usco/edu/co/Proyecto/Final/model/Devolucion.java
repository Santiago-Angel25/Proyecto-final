package usco.edu.co.Proyecto.Final.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Representa una solicitud de devolucion asociada con un producto comprado.
 */
@Entity
@Data
public class Devolucion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "detalle_pedido_id", nullable = false, unique = true)
    @JsonIgnoreProperties({"devolucion"})
    private DetallePedido detallePedido;

    @Column(length = 700)
    private String motivo;

    @Column(nullable = false)
    private String estado = "SOLICITADA";

    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    private LocalDateTime fechaActualizacion;
}
