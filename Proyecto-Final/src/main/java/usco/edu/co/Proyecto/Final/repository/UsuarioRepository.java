package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.Usuario;

import java.util.Optional;

/**
 * Permite consultar y almacenar los usuarios en la base de datos.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    /**
     * Busca un usuario mediante su correo electronico.
     */
    Optional<Usuario> findByCorreo(String correo);
}
