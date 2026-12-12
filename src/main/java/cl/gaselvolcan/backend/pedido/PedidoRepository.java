package cl.gaselvolcan.backend.pedido;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByClienteIdOrderById(Long clienteId);
    List<Pedido> findByRepartidorIdOrderById(Long repartidorId);
}
