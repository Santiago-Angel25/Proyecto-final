package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.Wishlist;

import java.util.Optional;

/**
 * Permite consultar y almacenar las listas de deseos en la base de datos.
 */
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    /**
     * Busca la lista de deseos asociada con un usuario.
     */
    Optional<Wishlist> findByUsuarioId(Long usuarioId);
}
