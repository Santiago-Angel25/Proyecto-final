package usco.edu.co.Proyecto.Final.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Entrada inmutable de la bitacora de cambios relevantes del sistema.
 */
@Entity
@Table(
        name = "auditoria",
        indexes = {
                @Index(name = "idx_auditoria_fecha", columnList = "fecha"),
                @Index(name = "idx_auditoria_entidad_registro", columnList = "entidad, registro_id"),
                @Index(name = "idx_auditoria_usuario", columnList = "usuario_id")
        }
)
@Data
public class Auditoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String accion;

    @Column(nullable = false, length = 80)
    private String entidad;

    @Column(name = "registro_id")
    private Long registroId;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "usuario_correo", length = 255)
    private String usuarioCorreo;

    @Column(name = "usuario_rol", length = 50)
    private String usuarioRol;

    @Column(columnDefinition = "TEXT")
    private String detalle;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();
}
