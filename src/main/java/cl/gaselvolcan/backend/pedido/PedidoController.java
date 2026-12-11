package cl.gaselvolcan.backend.pedido;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoService.PedidoDTO crear(@Valid @RequestBody PedidoRequest solicitud,
                                         Authentication autenticacion) {
        return service.crear(solicitud, autenticacion == null ? null : autenticacion.getName());
    }

    @GetMapping
    public List<PedidoService.PedidoDTO> listar(Authentication autenticacion) {
        return service.listar(autenticacion.getName());
    }

    @PutMapping("/{id}/repartidor")
    public PedidoService.PedidoDTO asignar(@PathVariable Long id,
                                           @RequestBody AsignacionRequest solicitud) {
        return service.asignarRepartidor(id, solicitud.repartidorRun());
    }

    @PutMapping("/{id}/estado")
    public PedidoService.PedidoDTO estado(@PathVariable Long id,
                                          @Valid @RequestBody EstadoRequest solicitud,
                                          Authentication autenticacion) {
        return service.cambiarEstado(id, solicitud.estado(), autenticacion.getName());
    }

    public record PedidoRequest(
            @NotEmpty List<@Valid ItemRequest> items,
            @NotNull @Pattern(regexp = "efectivo|tarjeta") String metodoPago,
            @NotNull PedidoService.DireccionDTO direccion) {
    }

    public record AsignacionRequest(String repartidorRun) {
    }

    public record EstadoRequest(@NotBlank String estado) {
    }
}
