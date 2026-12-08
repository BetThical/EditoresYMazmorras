package usc.etse.editoresymazmorras.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import usc.etse.editoresymazmorras.model.RefreshToken;
import usc.etse.editoresymazmorras.model.Usuario;

//Repositorio de tokens de refresco.
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

    Optional<RefreshToken> findByTokenAndRevogadoFalse(String token);

    void deleteByUsuario(Usuario usuario);
}
