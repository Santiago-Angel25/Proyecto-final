package usco.edu.co.Proyecto.Final.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;

/**
 * Obtiene y valida al usuario asociado con la sesion autenticada.
 */
@Service
public class AuthUsuarioService {

    private final UsuarioRepository usuarioRepository;

    /**
     * Inicializa AuthUsuarioService con las dependencias necesarias para su funcionamiento.
     */
    public AuthUsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Obtiene el usuario autenticado actualmente o informa si la sesion no es valida.
     */
    public Usuario obtenerUsuario(Authentication authentication) {
        if (authentication == null || authentication.getName() == null || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesion");
        }

        return usuarioRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario autenticado no encontrado"));
    }
}
