package usc.etse.editoresymazmorras.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usc.etse.editoresymazmorras.model.Cofre;
import usc.etse.editoresymazmorras.model.CofreJuego;
import usc.etse.editoresymazmorras.model.ElementoJuegoId;
import usc.etse.editoresymazmorras.model.ElementoMazmorraId;

import java.util.List;

public interface CofreJuegoRepository extends JpaRepository<CofreJuego, ElementoJuegoId> {

    List<Cofre> findByIdJuego(Long juego);

    void deleteByIdJuego(Long juego);
}
