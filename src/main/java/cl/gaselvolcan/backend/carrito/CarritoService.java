package cl.gaselvolcan.backend.carrito;

import cl.gaselvolcan.backend.pedido.ItemRequest;
import cl.gaselvolcan.backend.producto.Producto;
import cl.gaselvolcan.backend.producto.ProductoRepository;
import cl.gaselvolcan.backend.usuario.Usuario;
import cl.gaselvolcan.backend.usuario.UsuarioRepository;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CarritoService {

    private final ItemCarritoRepository items;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public CarritoService(ItemCarritoRepository items, ProductoRepository productos,
                          UsuarioRepository usuarios) {
        this.items = items;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<ItemDTO> obtener(String correo) {
        return items.findByUsuarioIdOrderById(usuario(correo).getId()).stream()
                .filter(item -> Boolean.TRUE.equals(item.getProducto().getActivo()))
                .map(this::aDTO)
                .toList();
    }

    public List<ItemDTO> reemplazar(String correo, List<ItemRequest> nuevos) {
        Usuario usuario = usuario(correo);
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        nuevos.forEach(item -> cantidades.merge(item.productoId(), item.cantidad(), Math::addExact));

        // Actualiza o borra lo existente y agrega lo nuevo (evita chocar con la llave única)
        for (ItemCarrito actual : items.findByUsuarioIdOrderById(usuario.getId())) {
            Integer cantidad = cantidades.remove(actual.getProducto().getId());
            if (cantidad == null) {
                items.delete(actual);
            } else {
                actual.setCantidad(cantidad);
            }
        }
        cantidades.forEach((productoId, cantidad) -> {
            Producto producto = productos.findById(productoId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Producto no encontrado."));
            items.save(new ItemCarrito(usuario, producto, cantidad));
        });
        return obtener(correo);
    }

    private Usuario usuario(String correo) {
        return usuarios.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuario no encontrado."));
    }

    private ItemDTO aDTO(ItemCarrito item) {
        Producto p = item.getProducto();
        return new ItemDTO(p.getId(), p.getNombre(), p.getPrecioFinal(), p.getDescuento(),
                p.getStock(), p.getImagen(), p.getCategoriaNombre(), item.getCantidad());
    }

    public record ItemDTO(Long id, String nombre, BigDecimal precio, Integer descuento,
                          Integer stock, String imagen, String categoria, Integer cantidad) {
    }
}
