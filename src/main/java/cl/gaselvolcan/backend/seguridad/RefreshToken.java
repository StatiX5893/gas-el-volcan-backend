package cl.gaselvolcan.backend.seguridad;

import cl.gaselvolcan.backend.usuario.Usuario;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Solo se guarda el hash, nunca el token
    @Column(nullable = false, unique = true, length = 64)
    private String hash;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private Instant expira;

    protected RefreshToken() {
    }

    public RefreshToken(String hash, Usuario usuario, Instant expira) {
        this.hash = hash;
        this.usuario = usuario;
        this.expira = expira;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Instant getExpira() { return expira; }
}
