package cl.gaselvolcan.backend.usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByRun(String run);
    Optional<Usuario> findByRun(String run);
    java.util.List<Usuario> findByActivoTrue();

    boolean existsByCorreo(String correo);

    java.util.Optional<Usuario> findByCorreo(String correo);
}