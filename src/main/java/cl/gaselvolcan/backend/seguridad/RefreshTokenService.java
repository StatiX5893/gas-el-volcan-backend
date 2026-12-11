package cl.gaselvolcan.backend.seguridad;

import cl.gaselvolcan.backend.usuario.Usuario;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RefreshTokenService {

    private static final Duration DURACION = Duration.ofDays(7);
    private final SecureRandom aleatorio = new SecureRandom();
    private final RefreshTokenRepository repository;

    public RefreshTokenService(RefreshTokenRepository repository) {
        this.repository = repository;
    }

    public String crear(Usuario usuario) {
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(new RefreshToken(hash(token), usuario, Instant.now().plus(DURACION)));
        return token;
    }

    // Cada refresh token sirve una sola vez (rotación)
    public Usuario consumir(String token) {
        RefreshToken guardado = repository.findByHash(hash(token)).orElseThrow(this::invalido);
        Usuario usuario = guardado.getUsuario();
        if (repository.consumir(guardado.getId()) == 0
                || guardado.getExpira().isBefore(Instant.now())
                || !Boolean.TRUE.equals(usuario.getActivo())) {
            throw invalido();
        }
        return usuario;
    }

    public void revocar(String token) {
        repository.findByHash(hash(token)).ifPresent(t -> repository.consumir(t.getId()));
    }

    private ResponseStatusException invalido() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesión expiró.");
    }

    private String hash(String token) {
        try {
            byte[] resumen = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }
}
