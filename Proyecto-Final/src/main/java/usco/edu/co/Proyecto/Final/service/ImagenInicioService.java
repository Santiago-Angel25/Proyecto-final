package usco.edu.co.Proyecto.Final.service;

import org.springframework.stereotype.Service;
import usco.edu.co.Proyecto.Final.dto.ImagenInicioRequest;
import usco.edu.co.Proyecto.Final.model.ImagenInicio;
import usco.edu.co.Proyecto.Final.repository.ImagenInicioRepository;

import java.util.List;

@Service
public class ImagenInicioService {

    private final ImagenInicioRepository imagenInicioRepository;

    public ImagenInicioService(ImagenInicioRepository imagenInicioRepository) {
        this.imagenInicioRepository = imagenInicioRepository;
    }

    public List<ImagenInicio> listar() {
        return imagenInicioRepository.findAll();
    }

    public ImagenInicio actualizar(String clave, ImagenInicioRequest request) {
        ImagenInicio imagen = imagenInicioRepository.findByClave(clave).orElseGet(() -> {
            ImagenInicio nueva = new ImagenInicio();
            nueva.setClave(clave);
            return nueva;
        });
        imagen.setTitulo(request.titulo() == null ? "" : request.titulo().trim());
        imagen.setImagenUrl(request.imagenUrl().trim());
        return imagenInicioRepository.save(imagen);
    }
}
