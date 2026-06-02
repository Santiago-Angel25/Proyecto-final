package usco.edu.co.Proyecto.Final.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configura la documentacion interactiva de la API y su esquema de autenticacion.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Define la informacion general y el esquema de seguridad mostrados en la documentacion OpenAPI.
     */
    @Bean
    public OpenAPI ecommerceDeportivoOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server().url("https://localhost:8443").description("Servidor local HTTPS"),
                        new Server().url("http://localhost:8080").description("Servidor local HTTP alternativo")
                ))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT en el encabezado Authorization: Bearer {token}"))
                        .addSecuritySchemes("sessionAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("JSESSIONID")
                                .description("Sesion web iniciada desde /sesion o /api/usuarios/login")))
                .info(new Info()
                        .title("E-commerce Deportivo API")
                        .description("""
                                Documentacion de la API REST del e-commerce deportivo.
                                Incluye autenticacion, catalogo, carrito, wishlist, pedidos,
                                panel vendedor, administracion, banners, footer y comentarios.
                                """)
                        .contact(new Contact()
                                .name("Proyecto Final")
                                .email("admin@tienda.com"))
                        .version("v1"))
                .tags(List.of(
                        new Tag().name("Usuarios").description("Registro, login, perfil, foto y cambio de contrasena"),
                        new Tag().name("Productos").description("Catalogo publico y gestion de productos del vendedor"),
                        new Tag().name("Carrito").description("Productos seleccionados para compra"),
                        new Tag().name("Wishlist").description("Lista de deseos del comprador"),
                        new Tag().name("Pedidos").description("Compra, historial y seguimiento de envios"),
                        new Tag().name("Comentarios").description("Resenas y calificaciones de productos"),
                        new Tag().name("Vendedores").description("Perfil publico de vendedor y tienda"),
                        new Tag().name("Solicitudes de vendedor").description("Solicitud, aprobacion y rechazo de vendedores"),
                        new Tag().name("Administracion").description("Panel administrativo y contenido editable"),
                        new Tag().name("Contenido visual").description("Banners e imagenes del inicio"),
                        new Tag().name("Sitio publico").description("Datos publicos reutilizados por el sitio")
                ));
    }
}
