package cl.gaselvolcan.backend.seguridad;

import cl.gaselvolcan.backend.usuario.Usuario;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtService {

    private final JwtEncoder encoder;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("gas-el-volcan")
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(3600))
                .subject(usuario.getCorreo())
                .claim("roles", List.of("ROLE_" + usuario.getRol().name()))
                .build();

        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();

        return encoder.encode(
                JwtEncoderParameters.from(encabezado, claims)
        ).getTokenValue();
    }
}