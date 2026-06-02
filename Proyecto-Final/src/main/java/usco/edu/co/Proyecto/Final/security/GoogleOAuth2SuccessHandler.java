package usco.edu.co.Proyecto.Final.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;
import usco.edu.co.Proyecto.Final.service.UsuarioService;

import java.io.IOException;

/**
 * Procesa el resultado del inicio de sesion con Google y decide la redireccion adecuada.
 */
@Component
public class GoogleOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    public static final String OAUTH_EMAIL = "oauthGoogleEmail";
    public static final String OAUTH_NOMBRE = "oauthGoogleNombre";
    public static final String OAUTH_APELLIDO = "oauthGoogleApellido";
    public static final String OAUTH_FOTO = "oauthGoogleFoto";

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    /**
     * Inicializa GoogleOAuth2SuccessHandler con las dependencias necesarias para su funcionamiento.
     */
    public GoogleOAuth2SuccessHandler(UsuarioRepository usuarioRepository, UsuarioService usuarioService) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
    }

    /**
     * Procesa el inicio de sesion con Google y redirige al usuario segun su estado de registro.
     */
    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String correo = limpiar(oauthUser.getAttribute("email")).toLowerCase();

        if (correo.isBlank()) {
            response.sendRedirect("/login?googleError=email");
            return;
        }

        Usuario usuario = usuarioRepository.findByCorreo(correo).orElse(null);
        if (usuario != null) {
            String foto = limpiar(oauthUser.getAttribute("picture"));
            if ((usuario.getFotoPerfilUrl() == null || usuario.getFotoPerfilUrl().isBlank()) && !foto.isBlank()) {
                usuario.setFotoPerfilUrl(foto);
                usuarioRepository.save(usuario);
            }

            usuarioService.autenticarEnSesion(usuario, request);
            response.sendRedirect(usuarioService.rutaPorRol(usuario.getRol()));
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(OAUTH_EMAIL, correo);
        session.setAttribute(OAUTH_NOMBRE, nombreDesdeGoogle(oauthUser));
        session.setAttribute(OAUTH_APELLIDO, apellidoDesdeGoogle(oauthUser));
        session.setAttribute(OAUTH_FOTO, limpiar(oauthUser.getAttribute("picture")));
        response.sendRedirect("/oauth/completar-registro");
    }

    private String nombreDesdeGoogle(OAuth2User oauthUser) {
        String givenName = limpiar(oauthUser.getAttribute("given_name"));
        if (!givenName.isBlank()) {
            return givenName;
        }

        String name = limpiar(oauthUser.getAttribute("name"));
        int spaceIndex = name.indexOf(' ');
        return spaceIndex > 0 ? name.substring(0, spaceIndex) : name;
    }

    private String apellidoDesdeGoogle(OAuth2User oauthUser) {
        String familyName = limpiar(oauthUser.getAttribute("family_name"));
        if (!familyName.isBlank()) {
            return familyName;
        }

        String name = limpiar(oauthUser.getAttribute("name"));
        int spaceIndex = name.indexOf(' ');
        return spaceIndex > 0 ? name.substring(spaceIndex + 1).trim() : "";
    }

    private String limpiar(Object value) {
        return value == null ? "" : value.toString().trim();
    }
}
