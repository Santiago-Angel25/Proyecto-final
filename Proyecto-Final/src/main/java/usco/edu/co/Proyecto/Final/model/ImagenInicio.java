package usco.edu.co.Proyecto.Final.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

/**
 * Representa una imagen editable utilizada en una seccion de la pagina principal.
 */
@Entity
@Data
public class ImagenInicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String clave;

    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String imagenUrl;
}
