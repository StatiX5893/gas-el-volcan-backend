package cl.gaselvolcan.backend.carrito;

import cl.gaselvolcan.backend.pedido.ItemRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carrito")
public class CarritoController {

    private final CarritoService service;

    public CarritoController(CarritoService service) {
        this.service = service;
    }

    @GetMapping
    public List<CarritoService.ItemDTO> obtener(Authentication autenticacion) {
        return service.obtener(autenticacion.getName());
    }

    @PutMapping
    public List<CarritoService.ItemDTO> reemplazar(@Valid @RequestBody CarritoRequest solicitud,
                                                   Authentication autenticacion) {
        return service.reemplazar(autenticacion.getName(), solicitud.items());
    }

    public record CarritoRequest(@NotNull List<@Valid ItemRequest> items) {
    }
}
