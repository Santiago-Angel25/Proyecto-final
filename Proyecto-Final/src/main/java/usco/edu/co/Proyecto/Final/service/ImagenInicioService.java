package usco.edu.co.Proyecto.Final.service;

import org.springframework.stereotype.Service;
import usco.edu.co.Proyecto.Final.dto.ImagenInicioRequest;
import usco.edu.co.Proyecto.Final.model.ImagenInicio;
import usco.edu.co.Proyecto.Final.repository.ImagenInicioRepository;

import java.util.List;

/**
 * Gestiona las imagenes configurables que aparecen en la pagina principal.
 */
@Service
public class ImagenInicioService {

    private final ImagenInicioRepository imagenInicioRepository;
    private final AuditoriaService auditoriaService;

    /**
     * Inicializa ImagenInicioService con las dependencias necesarias para su funcionamiento.
     */
    public ImagenInicioService(ImagenInicioRepository imagenInicioRepository, AuditoriaService auditoriaService) {
        this.imagenInicioRepository = imagenInicioRepository;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Obtiene los registros disponibles de las imagenes configurables del inicio.
     */
    public List<ImagenInicio> listar() {
        return imagenInicioRepository.findAll();
    }

    /**
     * Actualiza la informacion de las imagenes configurables del inicio segun los datos recibidos.
     */
    public ImagenInicio actualizar(String clave, ImagenInicioRequest request) {
        ImagenInicio imagen = imagenInicioRepository.findByClave(clave).orElseGet(() -> {
            ImagenInicio nueva = new ImagenInicio();
            nueva.setClave(clave);
            return nueva;
        });
        imagen.setTitulo(request.titulo() == null ? "" : request.titulo().trim());
        imagen.setImagenUrl(request.imagenUrl().trim());
        ImagenInicio guardada = imagenInicioRepository.save(imagen);
        auditoriaService.registrar("ACTUALIZAR", "IMAGEN_INICIO", guardada.getId(), "Imagen de inicio actualizada: " + clave);
        return guardada;
    }
}
