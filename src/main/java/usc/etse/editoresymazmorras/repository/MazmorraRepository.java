package usc.etse.editoresymazmorras.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import usc.etse.editoresymazmorras.model.Mazmorra;

//Repositorio de mazmorras.
public interface MazmorraRepository extends JpaRepository<Mazmorra, Long> {

    // Mazmorras creadas por un usuario concreto (filtro por creador).
    List<Mazmorra> findByCreador(UUID creador);
}
