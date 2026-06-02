package usco.edu.co.Proyecto.Final.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Valida y almacena las imagenes cargadas desde la aplicacion.
 */
@Service
public class FileUploadService {

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private final Path uploadRoot = Path.of("uploads").toAbsolutePath().normalize();

    /**
     * Valida y almacena una imagen cargada por el usuario en la carpeta indicada.
     */
    public String guardarImagen(MultipartFile archivo, String carpeta) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes seleccionar una imagen");
        }

        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo debe ser una imagen");
        }

        String original = archivo.getOriginalFilename() == null ? "" : archivo.getOriginalFilename();
        String extension = obtenerExtension(original);
        if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato de imagen no permitido");
        }

        try {
            String carpetaLimpia = carpeta == null || carpeta.isBlank() ? "imagenes" : carpeta.replaceAll("[^a-zA-Z0-9_-]", "");
            Path destinoCarpeta = uploadRoot.resolve(carpetaLimpia).normalize();
            if (!destinoCarpeta.startsWith(uploadRoot)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ruta de carga invalida");
            }

            Files.createDirectories(destinoCarpeta);
            String nombreArchivo = UUID.randomUUID() + "." + extension;
            Path destino = destinoCarpeta.resolve(nombreArchivo);
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + carpetaLimpia + "/" + nombreArchivo;
        } catch (IOException error) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No fue posible guardar la imagen");
        }
    }

    private String obtenerExtension(String nombre) {
        int punto = nombre.lastIndexOf('.');
        if (punto < 0 || punto == nombre.length() - 1) {
            return "";
        }
        return nombre.substring(punto + 1).toLowerCase(Locale.ROOT);
    }
}
