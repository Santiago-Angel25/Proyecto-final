package usco.edu.co.Proyecto.Final.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import usco.edu.co.Proyecto.Final.repository.UsuarioRepository;
import usco.edu.co.Proyecto.Final.security.JwtAuthenticationFilter;
import usco.edu.co.Proyecto.Final.security.GoogleOAuth2SuccessHandler;

/**
 * Define las reglas de acceso, los roles permitidos y los mecanismos de autenticacion.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Configura las rutas publicas, los permisos por rol y los mecanismos de autenticacion de la aplicacion.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            GoogleOAuth2SuccessHandler googleOAuth2SuccessHandler
    ) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/inicio",
                                "/index.html",
                                "/sesion",
                                "/login",
                                "/oauth/completar-registro",
                                "/oauth2/**",
                                "/login/oauth2/**",
                                "/secion.html",
                                "/html/secion.html",
                                "/css/**",
                                "/js/**",
                                "/uploads/**",
                                "/images/**",
                                "/assets/**",
                                "/producto/**",
                                "/productos/**",
                                "/vendedor/**",
                                "/tienda/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/usuarios", "/api/usuarios/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/usuarios/actual").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/banners").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/site/footer").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/imagenes-inicio").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/productos/mis-productos", "/api/productos/mis-estadisticas").hasRole("VENDEDOR")
                        .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/vendedores/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/productos/imagenes").hasRole("VENDEDOR")
                        .requestMatchers("/api/carrito/**").hasAnyRole("COMPRADOR", "VENDEDOR", "ADMIN")
                        .requestMatchers("/api/wishlist/**").hasAnyRole("COMPRADOR", "VENDEDOR", "ADMIN")
                        .requestMatchers("/api/devoluciones/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/devoluciones/vendedor/**").hasRole("VENDEDOR")
                        .requestMatchers("/api/devoluciones/**").hasAnyRole("COMPRADOR", "VENDEDOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/pedidos").hasAnyRole("COMPRADOR", "VENDEDOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/pedidos/mis-pedidos").hasAnyRole("COMPRADOR", "VENDEDOR", "ADMIN")
                        .requestMatchers("/api/pedidos/vendedor/**").hasRole("VENDEDOR")
                        .requestMatchers(HttpMethod.GET, "/api/comentarios/producto/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/comentarios").hasAnyRole("COMPRADOR", "VENDEDOR", "ADMIN")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/solicitudes-vendedor").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/solicitudes-vendedor/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/productos").hasRole("VENDEDOR")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("VENDEDOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasAnyRole("VENDEDOR", "ADMIN")
                        .requestMatchers("/admin", "/admin/**", "/panel-admin", "/inicio-editor", "/html/panel-admin.html", "/html/admin-inicio-editor.html").hasRole("ADMIN")
                        .requestMatchers("/mi-panel", "/panel").authenticated()
                        .requestMatchers("/catalogo", "/catalogo/**").permitAll()
                        .requestMatchers("/checkout", "/pagar").hasAnyRole("COMPRADOR", "VENDEDOR", "ADMIN")
                        .requestMatchers("/panel-comprador", "/panel-comrador", "/comprador/panel", "/html/panel-comprador.html").hasAnyRole("COMPRADOR", "VENDEDOR", "ADMIN")
                        .requestMatchers("/panel-vendedor", "/vendedor/panel", "/html/panel-vendedor.html").hasRole("VENDEDOR")
                        .requestMatchers("/registro-vendedor", "/vendedor/registro", "/vendedor.html", "/html/registro-vendedor.html").authenticated()
                        .requestMatchers("/api/solicitudes-vendedor/**").authenticated()
                        .requestMatchers("/api/usuarios/**").authenticated()
                        .anyRequest().authenticated()
                )
                .csrf(csrf -> csrf.disable())
                .formLogin(login -> login
                        .loginPage("/login")
                        .successHandler(successHandler())
                        .permitAll()
                )
                .oauth2Login(oauth -> oauth
                        .loginPage("/login")
                        .successHandler(googleOAuth2SuccessHandler)
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception.accessDeniedPage("/sin-permiso"))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * Carga los datos de autenticacion de un usuario a partir de su correo electronico.
     */
    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
        return username -> usuarioRepository.findByCorreo(username)
                .map(usuario -> User.withUsername(usuario.getCorreo())
                        .password(usuario.getPassword())
                        .roles(normalizarRol(usuario.getRol()))
                        .build())
                .orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("Usuario no encontrado"));
    }

    /**
     * Redirige al usuario al panel correspondiente despues de iniciar sesion correctamente.
     */
    @Bean
    public AuthenticationSuccessHandler successHandler() {
        return (request, response, authentication) -> {
            String redirect = authentication.getAuthorities().stream()
                    .map(Object::toString)
                    .filter(authority -> authority.startsWith("ROLE_"))
                    .findFirst()
                    .map(authority -> switch (authority) {
                        case "ROLE_ADMIN", "ROLE_ADMINISTRADOR" -> "/panel-admin";
                        case "ROLE_VENDEDOR" -> "/panel-vendedor";
                        case "ROLE_COMPRADOR" -> "/";
                        default -> "/";
                    })
                    .orElse("/");

            response.sendRedirect(redirect);
        };
    }

    /**
     * Expone el administrador de autenticacion utilizado por Spring Security.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Crea el codificador utilizado para proteger las contrasenas almacenadas.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    private String normalizarRol(String rol) {
        if (rol == null || rol.isBlank()) {
            return "COMPRADOR";
        }

        return rol.replace("ROLE_", "").trim().toUpperCase();
    }
}
