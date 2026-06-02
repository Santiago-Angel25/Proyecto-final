package usco.edu.co.Proyecto.Final.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.Proyecto.Final.model.Carrito;

import java.util.Optional;

/**
 * Permite consultar y almacenar los carritos de compras en la base de datos.
 */
public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    /**
     * Busca el carrito asignado a un usuario.
     */
    Optional<Carrito> findByUsuarioId(Long usuarioId);
}
