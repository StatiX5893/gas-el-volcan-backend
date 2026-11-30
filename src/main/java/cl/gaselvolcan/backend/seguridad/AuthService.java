package cl.gaselvolcan.backend.seguridad;

import cl.gaselvolcan.backend.usuario.Rol;
import cl.gaselvolcan.backend.usuario.Usuario;
import cl.gaselvolcan.backend.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Set;

@Service
public class AuthService {

    private static final Map<String, Set<String>> COMUNAS_POR_REGION = Map.of(
            "Ñuble", Set.of(
                    "Chillán", "Chillán Viejo", "Bulnes", "Quillón",
                    "El Carmen", "Pinto", "San Ignacio"),
            "Biobío", Set.of("Los Ángeles", "Concepción"),
            "La Araucanía", Set.of("Temuco")
    );

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public RespuestaAuth registrar(
            String run,
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            String correo,
            String clave,
            String region,
            String comuna,
            String calle,
            String numero,
            String departamento,
            String referencia) {

        String runNormalizado = run.trim().toUpperCase();
        String correoNormalizado = correo.trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ese correo ya está registrado.");
        }

        if (usuarioRepository.existsByRun(runNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ese RUN ya está registrado.");
        }

        validarDireccion(region, comuna, calle, numero, departamento, referencia);

        Usuario usuario = new Usuario();
        usuario.setRun(runNormalizado);
        usuario.setNombre(nombre.trim());
        usuario.setApellidoPaterno(apellidoPaterno.trim());
        usuario.setApellidoMaterno(apellidoMaterno.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setClaveHash(passwordEncoder.encode(clave));
        usuario.setRol(Rol.CLIENTE);
        usuario.setRegion(region.trim());
        usuario.setComuna(comuna.trim());
        usuario.setCalle(calle.trim());
        usuario.setNumero(numero.trim());
        usuario.setDepartamento(textoOpcional(departamento));
        usuario.setReferencia(textoOpcional(referencia));
        usuario.setActivo(true);

        usuario = usuarioRepository.save(usuario);
        return crearRespuesta(usuario);
    }

    public RespuestaAuth iniciarSesion(String correo, String clave) {
        String correoNormalizado = correo.trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(correoNormalizado, clave));

        Usuario usuario = usuarioRepository.findByCorreo(correoNormalizado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Correo o contraseña incorrectos."));

        return crearRespuesta(usuario);
    }

    private void validarDireccion(
            String region,
            String comuna,
            String calle,
            String numero,
            String departamento,
            String referencia) {

        String regionLimpia = region.trim();
        String comunaLimpia = comuna.trim();
        String calleLimpia = calle.trim();
        String numeroLimpio = numero.trim();
        String departamentoLimpio = departamento == null ? "" : departamento.trim();
        String referenciaLimpia = referencia == null ? "" : referencia.trim();

        if (!COMUNAS_POR_REGION
                .getOrDefault(regionLimpia, Set.of())
                .contains(comunaLimpia)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selecciona una región y comuna válidas para el despacho.");
        }

        if (calleLimpia.length() < 3 || calleLimpia.length() > 120) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La calle debe tener entre 3 y 120 caracteres.");
        }

        if (!numeroLimpio.matches("^\\d+[A-Za-z0-9/-]*$")
                || numeroLimpio.length() > 15) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingresa un número de domicilio válido.");
        }

        if (departamentoLimpio.length() > 40
                || referenciaLimpia.length() > 120) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El departamento o la referencia superan el máximo permitido.");
        }
    }

    private String textoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private RespuestaAuth crearRespuesta(Usuario usuario) {
        return new RespuestaAuth(
                jwtService.generarToken(usuario),
                usuario.getId(),
                usuario.getRun(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol().name());
    }

    public record RespuestaAuth(
            String token,
            Long usuarioId,
            String run,
            String nombre,
            String correo,
            String rol) {
    }
}