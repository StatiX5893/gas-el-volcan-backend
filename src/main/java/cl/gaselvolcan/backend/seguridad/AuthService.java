package cl.gaselvolcan.backend.seguridad;

import cl.gaselvolcan.backend.usuario.ValidadorDireccion;
import org.springframework.transaction.annotation.Transactional;
import cl.gaselvolcan.backend.usuario.Rol;
import cl.gaselvolcan.backend.usuario.Usuario;
import cl.gaselvolcan.backend.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


@Service
@Transactional
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {
        this.refreshTokenService = refreshTokenService;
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

        ValidadorDireccion.validar(region, comuna, calle, numero, departamento, referencia);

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

    public RespuestaAuth renovar(String refreshToken) {
        return crearRespuesta(refreshTokenService.consumir(refreshToken));
    }

    public void cerrarSesion(String refreshToken) {
        refreshTokenService.revocar(refreshToken);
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
                refreshTokenService.crear(usuario),
                usuario.getId(),
                usuario.getRun(),
                usuario.getNombre(),
                usuario.getApellidoPaterno(),
                usuario.getCorreo(),
                usuario.getRol().name(),
                usuario.getRegion(),
                usuario.getComuna(),
                usuario.getCalle(),
                usuario.getNumero(),
                usuario.getDepartamento(),
                usuario.getReferencia());
    }

    public record RespuestaAuth(
            String token,
            String refreshToken,
            Long usuarioId,
            String run,
            String nombre,
            String apellidoPaterno,
            String correo,
            String rol,
            String region,
            String comuna,
            String calle,
            String numero,
            String departamento,
            String referencia) {
    }
}
