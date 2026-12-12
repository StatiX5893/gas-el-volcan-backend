package cl.gaselvolcan.backend.pedido;

import cl.gaselvolcan.backend.producto.Producto;
import cl.gaselvolcan.backend.producto.ProductoRepository;
import cl.gaselvolcan.backend.usuario.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PedidoService {

    private static final Map<String, String> SIGUIENTE_ESTADO = Map.of(
            "pendiente", "preparacion",
            "preparacion", "camino",
            "camino", "entregado");

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public PedidoService(PedidoRepository pedidos, ProductoRepository productos,
                         UsuarioRepository usuarios) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    public PedidoDTO crear(PedidoController.PedidoRequest solicitud, String correo) {
        var d = solicitud.direccion();
        ValidadorDireccion.validar(d.region(), d.comuna(), d.calle(), d.numero(),
                d.departamento(), d.referencia());

        Pedido pedido = new Pedido();
        if (correo != null) {
            pedido.setCliente(usuarioPorCorreo(correo));
        }
        pedido.setMetodoPago(solicitud.metodoPago());
        pedido.setDireccion(d.region(), d.comuna(), d.calle(), d.numero(),
                d.departamento(), d.referencia());

        // TreeMap: junta ids repetidos y bloquea siempre en el mismo orden
        Map<Long, Integer> cantidades = new TreeMap<>();
        solicitud.items().forEach(item ->
                cantidades.merge(item.productoId(), item.cantidad(), Math::addExact));

        cantidades.forEach((productoId, cantidad) -> {
            Producto producto = productos.bloquear(productoId)
                    .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                    .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "Un producto ya no está disponible."));
            if (producto.getStock() < cantidad) {
                throw error(HttpStatus.CONFLICT, "Stock insuficiente para " + producto.getNombre());
            }
            producto.setStock(producto.getStock() - cantidad);
            pedido.agregarDetalle(new DetallePedido(producto, cantidad, producto.getPrecioFinal()));
        });

        return aDTO(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoDTO> listar(String correo) {
        Usuario usuario = usuarioPorCorreo(correo);
        List<Pedido> lista = switch (usuario.getRol()) {
            case ADMIN, VENDEDOR -> pedidos.findAll(Sort.by("id"));
            case CLIENTE -> pedidos.findByClienteIdOrderById(usuario.getId());
            case REPARTIDOR -> pedidos.findByRepartidorIdOrderById(usuario.getId());
        };
        return lista.stream().map(this::aDTO).toList();
    }

    public PedidoDTO asignarRepartidor(Long id, String run) {
        Pedido pedido = buscar(id);
        if ("entregado".equals(pedido.getEstado())) {
            throw error(HttpStatus.CONFLICT, "No puedes modificar un pedido entregado.");
        }
        if (run == null || run.isBlank()) {
            pedido.setRepartidor(null);
        } else {
            pedido.setRepartidor(usuarios.findByRun(run)
                    .filter(u -> u.getRol() == Rol.REPARTIDOR && Boolean.TRUE.equals(u.getActivo()))
                    .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "El repartidor no existe.")));
        }
        return aDTO(pedido);
    }

    public PedidoDTO cambiarEstado(Long id, String estado, String correo) {
        Pedido pedido = buscar(id);
        if (pedido.getRepartidor() == null || !pedido.getRepartidor().getCorreo().equals(correo)) {
            throw error(HttpStatus.FORBIDDEN, "No tienes permiso para actualizar este pedido.");
        }
        if (!Objects.equals(SIGUIENTE_ESTADO.get(pedido.getEstado()), estado)) {
            throw error(HttpStatus.CONFLICT, "El cambio de estado no está permitido.");
        }
        pedido.setEstado(estado);
        return aDTO(pedido);
    }

    private Pedido buscar(Long id) {
        return pedidos.findById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "El pedido no existe."));
    }

    private Usuario usuarioPorCorreo(String correo) {
        return usuarios.findByCorreo(correo)
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Usuario no encontrado."));
    }

    private ResponseStatusException error(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }

    private PedidoDTO aDTO(Pedido p) {
        Usuario c = p.getCliente();
        Usuario r = p.getRepartidor();
        return new PedidoDTO(
                String.format("PED-%06d", p.getId()),
                p.getId(),
                p.getFecha(),
                c == null ? null : new ClienteDTO(c.getNombre() + " " + c.getApellidoPaterno(),
                        c.getCorreo(), c.getRol().name().toLowerCase()),
                p.getDetalles().stream().map(d -> new LineaDTO(d.getProducto().getId(),
                        d.getProducto().getNombre(), d.getPrecioUnitario(), d.getCantidad())).toList(),
                p.getTotal(),
                p.getMetodoPago(),
                new DireccionDTO(p.getRegion(), p.getComuna(), p.getCalle(), p.getNumero(),
                        p.getDepartamento(), p.getReferencia()),
                p.getEstado(),
                r == null ? "" : r.getRun(),
                r == null ? "" : r.getNombre() + " " + r.getApellidoPaterno());
    }

    public record PedidoDTO(String id, Long numero, Instant fecha, ClienteDTO cliente,
                            List<LineaDTO> productos, BigDecimal total, String metodoPago,
                            DireccionDTO direccionEntrega, String estado,
                            String repartidorRun, String repartidorNombre) {
    }

    public record ClienteDTO(String nombre, String correo, String rol) {
    }

    public record LineaDTO(Long id, String nombre, BigDecimal precio, Integer cantidad) {
    }

    public record DireccionDTO(String region, String comuna, String calle, String numero,
                               String departamento, String referencia) {
    }
}
