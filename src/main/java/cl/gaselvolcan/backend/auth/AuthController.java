package cl.gaselvolcan.backend.auth;

import cl.gaselvolcan.backend.seguridad.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthService.RespuestaAuth registrar(
            @Valid @RequestBody RegistroRequest solicitud) {
        return authService.registrar(
                solicitud.run(),
                solicitud.nombre(),
                solicitud.apellidoPaterno(),
                solicitud.apellidoMaterno(),
                solicitud.correo(),
                solicitud.clave(),
                solicitud.region(),
                solicitud.comuna(),
                solicitud.calle(),
                solicitud.numero(),
                solicitud.departamento(),
                solicitud.referencia());
    }

    @PostMapping("/login")
    public AuthService.RespuestaAuth iniciarSesion(
            @Valid @RequestBody LoginRequest solicitud) {
        return authService.iniciarSesion(
                solicitud.correo(),
                solicitud.clave());
    }

    @PostMapping("/refresh")
    public AuthService.RespuestaAuth renovar(@Valid @RequestBody RefreshRequest solicitud) {
        return authService.renovar(solicitud.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cerrarSesion(@Valid @RequestBody RefreshRequest solicitud) {
        authService.cerrarSesion(solicitud.refreshToken());
    }

    public record RefreshRequest(@NotBlank String refreshToken) {
    }

    public record RegistroRequest(
            @NotBlank @Size(max = 12) String run,
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellidoPaterno,
            @NotBlank @Size(max = 80) String apellidoMaterno,
            @NotBlank @Email @Size(max = 120) String correo,
            @NotBlank @Size(min = 8, max = 72) String clave,
            @NotBlank @Size(max = 80) String region,
            @NotBlank @Size(max = 80) String comuna,
            @NotBlank @Size(min = 3, max = 120) String calle,
            @NotBlank @Size(max = 15)
            @Pattern(regexp = "^\\d+[A-Za-z0-9/-]*$") String numero,
            @Size(max = 40) String departamento,
            @Size(max = 120) String referencia) {
    }

    public record LoginRequest(
            @NotBlank @Email String correo,
            @NotBlank String clave) {
    }
}