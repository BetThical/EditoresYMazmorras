package usc.etse.editoresymazmorras.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usc.etse.editoresymazmorras.model.Juego;

public interface JuegoRepository extends JpaRepository<Juego, Long> {
}
