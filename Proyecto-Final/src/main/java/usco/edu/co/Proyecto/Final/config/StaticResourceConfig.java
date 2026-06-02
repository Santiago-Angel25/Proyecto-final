package usco.edu.co.Proyecto.Final.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/**
 * Configura el acceso web a las imagenes cargadas por los usuarios.
 */
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    /**
     * Permite servir desde el navegador los archivos cargados por los usuarios.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = Path.of("uploads").toAbsolutePath().normalize().toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(uploadPath);
    }
}
