package usc.etse.editoresymazmorras.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usc.etse.editoresymazmorras.model.CofreJuego;
import usc.etse.editoresymazmorras.model.ElementoJuegoId;

import java.util.List;

//Repositorio de cofres en los juegos.
public interface CofreJuegoRepository extends JpaRepository<CofreJuego, ElementoJuegoId> {

    List<CofreJuego> findByJuego(Long juego);

    void deleteByJuego(Long juego);
}
