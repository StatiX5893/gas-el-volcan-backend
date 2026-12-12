package cl.gaselvolcan.backend.usuario;

import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class ValidadorDireccion {

    private static final Map<String, Set<String>> COMUNAS_POR_REGION = Map.of(
            "Ñuble", Set.of("Chillán", "Chillán Viejo", "Bulnes", "Quillón",
                    "El Carmen", "Pinto", "San Ignacio"),
            "Biobío", Set.of("Los Ángeles", "Concepción"),
            "La Araucanía", Set.of("Temuco"));

    private ValidadorDireccion() {
    }

    public static void validar(String region, String comuna, String calle, String numero,
                               String departamento, String referencia) {
        if (!COMUNAS_POR_REGION.getOrDefault(limpio(region), Set.of()).contains(limpio(comuna))) {
            throw error("Selecciona una región y comuna válidas para el despacho.");
        }
        if (limpio(calle).length() < 3 || limpio(calle).length() > 120) {
            throw error("La calle debe tener entre 3 y 120 caracteres.");
        }
        if (!limpio(numero).matches("^\\d+[A-Za-z0-9/-]*$") || limpio(numero).length() > 15) {
            throw error("Ingresa un número de domicilio válido.");
        }
        if (limpio(departamento).length() > 40 || limpio(referencia).length() > 120) {
            throw error("El departamento o la referencia superan el máximo permitido.");
        }
    }

    private static String limpio(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private static ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje);
    }
}
