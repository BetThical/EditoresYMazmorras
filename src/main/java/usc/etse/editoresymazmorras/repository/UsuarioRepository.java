package usc.etse.editoresymazmorras.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import usc.etse.editoresymazmorras.model.Usuario;

//Repositorio de usuarios.
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    void removeById(UUID id);
}
