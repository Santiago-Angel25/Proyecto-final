package usco.edu.co.Proyecto.Final.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import usco.edu.co.Proyecto.Final.model.Producto;
import usco.edu.co.Proyecto.Final.model.Usuario;
import usco.edu.co.Proyecto.Final.model.Wishlist;
import usco.edu.co.Proyecto.Final.repository.ProductoRepository;
import usco.edu.co.Proyecto.Final.repository.WishlistRepository;

/**
 * Gestiona los productos guardados en la lista de deseos del usuario.
 */
@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductoRepository productoRepository;
    private final AuthUsuarioService authUsuarioService;

    /**
     * Inicializa WishlistService con las dependencias necesarias para su funcionamiento.
     */
    public WishlistService(
            WishlistRepository wishlistRepository,
            ProductoRepository productoRepository,
            AuthUsuarioService authUsuarioService
    ) {
        this.wishlistRepository = wishlistRepository;
        this.productoRepository = productoRepository;
        this.authUsuarioService = authUsuarioService;
    }

    /**
     * Obtiene la lista de deseos del usuario autenticado y lo crea si todavia no existe.
     */
    public Wishlist ver(Authentication authentication) {
        return obtenerOCrearWishlist(authUsuarioService.obtenerUsuario(authentication));
    }

    /**
     * Agrega el elemento solicitado a la lista de deseos del usuario autenticado.
     */
    public Wishlist agregar(Long productoId, Authentication authentication) {
        Usuario usuario = authUsuarioService.obtenerUsuario(authentication);
        Wishlist wishlist = obtenerOCrearWishlist(usuario);
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        if (producto.getVendedor() != null && producto.getVendedor().getId().equals(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes agregar tu propio producto a deseos");
        }
        wishlist.getProductos().add(producto);
        return wishlistRepository.save(wishlist);
    }

    /**
     * Elimina el elemento solicitado de la lista de deseos del usuario autenticado.
     */
    public Wishlist quitar(Long productoId, Authentication authentication) {
        Wishlist wishlist = ver(authentication);
        wishlist.getProductos().removeIf(producto -> producto.getId().equals(productoId));
        return wishlistRepository.save(wishlist);
    }

    private Wishlist obtenerOCrearWishlist(Usuario usuario) {
        return wishlistRepository.findByUsuarioId(usuario.getId()).orElseGet(() -> {
            Wishlist wishlist = new Wishlist();
            wishlist.setUsuario(usuario);
            return wishlistRepository.save(wishlist);
        });
    }
}
