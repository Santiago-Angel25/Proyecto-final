package usco.edu.co.Proyecto.Final.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.dto.LoginRequest;
import usco.edu.co.Proyecto.Final.dto.CambiarPasswordRequest;
import usco.edu.co.Proyecto.Final.dto.UsuarioPerfilRequest;
import usco.edu.co.Proyecto.Final.dto.UsuarioRegistroRequest;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;
import usco.edu.co.Proyecto.Final.security.JwtUtil;

import java.util.List;
import java.util.Map;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Usuario registrar(UsuarioRegistroRequest request) {
        if (usuarioRepository.findByCorreo(request.correo()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Correo ya registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setTipoDocumento(request.tipoDocumento().trim().toUpperCase());
        usuario.setNumeroDocumento(request.numeroDocumento().trim());
        usuario.setTelefono(request.telefono().trim());
        usuario.setCorreo(request.correo().trim().toLowerCase());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol("COMPRADOR");
        usuario.setSolicitudVendedor(null);

        return usuarioRepository.save(usuario);
    }

    public Map<String, Object> login(LoginRequest request, HttpServletRequest servletRequest) {
        Usuario usuario = usuarioRepository.findByCorreo(request.correo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (!passwordValido(request.password(), usuario)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Contrasena incorrecta");
        }

        autenticarUsuario(usuario, servletRequest);
        return Map.of(
                "id", usuario.getId(),
                "nombre", usuario.getNombre(),
                "apellido", usuario.getApellido(),
                "correo", usuario.getCorreo(),
                "rol", normalizarRol(usuario.getRol()),
                "token", jwtUtil.generateToken(usuario.getCorreo()),
                "redirectUrl", rutaPorRol(usuario.getRol())
        );
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario obtenerUsuarioActual(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            return null;
        }

        return usuarioRepository.findByCorreo(authentication.getName()).orElse(null);
    }

    public Usuario actualizarPerfil(Authentication authentication, UsuarioPerfilRequest request) {
        Usuario usuario = obtenerUsuarioActual(authentication);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesion");
        }

        if (request.nombre() != null && !request.nombre().isBlank()) {
            usuario.setNombre(request.nombre().trim());
        }
        if (request.apellido() != null && !request.apellido().isBlank()) {
            usuario.setApellido(request.apellido().trim());
        }
        if (request.telefono() != null && !request.telefono().isBlank()) {
            usuario.setTelefono(request.telefono().trim());
        }
        if (request.fotoPerfilUrl() != null) {
            usuario.setFotoPerfilUrl(request.fotoPerfilUrl().trim());
        }
        if (request.fotoTiendaUrl() != null) {
            usuario.setFotoTiendaUrl(request.fotoTiendaUrl().trim());
        }

        return usuarioRepository.save(usuario);
    }

    public void cambiarPassword(Authentication authentication, CambiarPasswordRequest request) {
        Usuario usuario = obtenerUsuarioActual(authentication);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesion");
        }
        if (!passwordValido(request.passwordActual(), usuario)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Contrasena actual incorrecta");
        }
        usuario.setPassword(passwordEncoder.encode(request.passwordNueva()));
        usuarioRepository.save(usuario);
    }

    private boolean passwordValido(String rawPassword, Usuario usuario) {
        String storedPassword = usuario.getPassword();

        if (storedPassword == null || storedPassword.isBlank()) {
            return false;
        }

        if (storedPassword.startsWith("{") && passwordEncoder.matches(rawPassword, storedPassword)) {
            return true;
        }

        if (storedPassword.equals(rawPassword)) {
            usuario.setPassword(passwordEncoder.encode(rawPassword));
            usuarioRepository.save(usuario);
            return true;
        }

        return false;
    }

    public void autenticarEnSesion(Usuario usuario, HttpServletRequest request) {
        autenticarUsuario(usuario, request);
    }

    private void autenticarUsuario(Usuario usuario, HttpServletRequest request) {
        String rol = normalizarRol(usuario.getRol());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                usuario.getCorreo(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + rol))
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        request.getSession(true).setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
    }

    private String normalizarRol(String rol) {
        if (rol == null || rol.isBlank()) {
            return "COMPRADOR";
        }

        return rol.replace("ROLE_", "").trim().toUpperCase();
    }

    public String rutaPorRol(String rol) {
        return switch (normalizarRol(rol)) {
            case "ADMIN", "ADMINISTRADOR" -> "/panel-admin";
            case "VENDEDOR" -> "/panel-vendedor";
            default -> "/";
        };
    }
}
