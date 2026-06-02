package usco.edu.co.Proyecto.Final.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

/**
 * Representa un banner configurable que puede mostrarse en el carrusel principal.
 */
@Entity
@Data
public class BannerCarrusel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String imagenUrl;
    private String enlace;
    private String textoBoton;
    private Boolean activo = true;


}
