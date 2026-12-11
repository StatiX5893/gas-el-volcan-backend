package cl.gaselvolcan.backend.seguridad;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByHash(String hash);

    // Devuelve 0 si otra petición ya lo usó
    @Modifying
    @Query("delete from RefreshToken t where t.id = :id")
    int consumir(@Param("id") Long id);
}
