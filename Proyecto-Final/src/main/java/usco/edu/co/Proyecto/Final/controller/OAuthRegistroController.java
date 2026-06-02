package usco.edu.co.Proyecto.Final.controller;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;
import usco.edu.co.Proyecto.Final.security.GoogleOAuth2SuccessHandler;
import usco.edu.co.Proyecto.Final.service.UsuarioService;
import usco.edu.co.Proyecto.Final.service.AuditoriaService;

import java.time.LocalDate;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Gestiona el formulario adicional requerido para completar un registro iniciado con Google.
 */
@Controller
@RequestMapping("/oauth")
@Hidden
public class OAuthRegistroController {

    private static final Pattern NOMBRE_PATTERN = Pattern.compile("^[\\p{L} ]{2,80}$");
    private static final Pattern DOCUMENTO_PATTERN = Pattern.compile("^[0-9]{6,15}$");
    private static final Pattern TELEFONO_PATTERN = Pattern.compile("^[0-9]{10}$");

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    /**
     * Inicializa OAuthRegistroController con las dependencias necesarias para su funcionamiento.
     */
    public OAuthRegistroController(
            UsuarioRepository usuarioRepository,
            UsuarioService usuarioService,
            PasswordEncoder passwordEncoder,
            AuditoriaService auditoriaService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Muestra el formulario para completar los datos faltantes despues del ingreso con Google.
     */
    @GetMapping("/completar-registro")
    public String completarRegistro(HttpSession session, Model model) {
        String correo = datoSesion(session, GoogleOAuth2SuccessHandler.OAUTH_EMAIL);
        if (correo.isBlank()) {
            return "redirect:/login";
        }

        model.addAttribute("correo", correo);
        model.addAttribute("nombre", datoSesion(session, GoogleOAuth2SuccessHandler.OAUTH_NOMBRE));
        model.addAttribute("apellido", datoSesion(session, GoogleOAuth2SuccessHandler.OAUTH_APELLIDO));
        return "oauth-completar-registro";
    }

    /**
     * Valida y guarda los datos adicionales del usuario registrado mediante Google.
     */
    @PostMapping("/completar-registro")
    public String guardarRegistro(
            @RequestParam String nombre,
            @RequestParam String apellido,
            @RequestParam LocalDate fechaNacimiento,
            @RequestParam String tipoDocumento,
            @RequestParam String numeroDocumento,
            @RequestParam String telefono,
            HttpSession session,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes
    ) {
        String correo = datoSesion(session, GoogleOAuth2SuccessHandler.OAUTH_EMAIL);
        if (correo.isBlank()) {
            return "redirect:/login";
        }

        String error = validar(nombre, apellido, fechaNacimiento, tipoDocumento, numeroDocumento, telefono);
        if (!error.isBlank()) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/oauth/completar-registro";
        }

        Usuario usuarioExistente = usuarioRepository.findByCorreo(correo).orElse(null);
        if (usuarioExistente != null) {
            usuarioService.autenticarEnSesion(usuarioExistente, request);
            limpiarSesionOAuth(session);
            return "redirect:" + usuarioService.rutaPorRol(usuarioExistente.getRol());
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setApellido(apellido.trim());
        usuario.setFechaNacimiento(fechaNacimiento);
        usuario.setTipoDocumento(tipoDocumento.trim().toUpperCase());
        usuario.setNumeroDocumento(numeroDocumento.trim());
        usuario.setTelefono(telefono.trim());
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode("Google-" + UUID.randomUUID() + "Aa1!"));
        usuario.setRol("COMPRADOR");
        usuario.setFotoPerfilUrl(datoSesion(session, GoogleOAuth2SuccessHandler.OAUTH_FOTO));

        usuario = usuarioRepository.save(usuario);
        auditoriaService.registrar("CREAR", "USUARIO", usuario.getId(), "Registro de usuario mediante Google OAuth", usuario);
        usuarioService.autenticarEnSesion(usuario, request);
        limpiarSesionOAuth(session);
        return "redirect:/";
    }

    private String validar(
            String nombre,
            String apellido,
            LocalDate fechaNacimiento,
            String tipoDocumento,
            String numeroDocumento,
            String telefono
    ) {
        if (!NOMBRE_PATTERN.matcher(valor(nombre)).matches()) {
            return "El nombre solo puede contener letras y espacios.";
        }
        if (!NOMBRE_PATTERN.matcher(valor(apellido)).matches()) {
            return "El apellido solo puede contener letras y espacios.";
        }
        if (fechaNacimiento == null || !fechaNacimiento.isBefore(LocalDate.now())) {
            return "La fecha de nacimiento debe estar en el pasado.";
        }
        if (LocalDate.now().minusYears(18).isBefore(fechaNacimiento)) {
            return "Debes ser mayor de 18 anos.";
        }
        if (!valor(tipoDocumento).matches("(?i)^(CEDULA|PASAPORTE|EXTRANJERO)$")) {
            return "Selecciona un tipo de documento valido.";
        }
        if (!DOCUMENTO_PATTERN.matcher(valor(numeroDocumento)).matches()) {
            return "El documento debe tener entre 6 y 15 digitos.";
        }
        if (!TELEFONO_PATTERN.matcher(valor(telefono)).matches()) {
            return "El telefono debe tener 10 digitos.";
        }
        return "";
    }

    private String datoSesion(HttpSession session, String key) {
        Object value = session.getAttribute(key);
        return value == null ? "" : value.toString().trim();
    }

    private String valor(String value) {
        return value == null ? "" : value.trim();
    }

    private void limpiarSesionOAuth(HttpSession session) {
        session.removeAttribute(GoogleOAuth2SuccessHandler.OAUTH_EMAIL);
        session.removeAttribute(GoogleOAuth2SuccessHandler.OAUTH_NOMBRE);
        session.removeAttribute(GoogleOAuth2SuccessHandler.OAUTH_APELLIDO);
        session.removeAttribute(GoogleOAuth2SuccessHandler.OAUTH_FOTO);
    }
}
