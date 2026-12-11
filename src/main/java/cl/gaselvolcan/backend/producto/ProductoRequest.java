package cl.gaselvolcan.backend.producto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoRequest(
        @Size(max = 20) String codigo,
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 80) String categoria,
        @Size(max = 1000) String descripcion,
        @NotNull @PositiveOrZero BigDecimal precio,
        @PositiveOrZero BigDecimal precioComercial,
        @Min(0) @Max(100) Integer descuento,
        @NotNull @Min(0) Integer stock,
        @Size(max = 255) String imagen) {
}
