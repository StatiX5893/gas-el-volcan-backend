package cl.gaselvolcan.backend.carrito;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemCarritoRepository extends JpaRepository<ItemCarrito, Long> {
    List<ItemCarrito> findByUsuarioIdOrderById(Long usuarioId);
}
