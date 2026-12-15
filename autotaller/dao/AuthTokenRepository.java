package pe.unsa.autotaller.dao;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.unsa.autotaller.model.AuthToken;

public interface AuthTokenRepository extends JpaRepository<AuthToken, String> {
    Optional<AuthToken> findByTokenAndExpiraEnAfter(String token, Instant ahora);
}
