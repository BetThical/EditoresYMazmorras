package usc.etse.editoresymazmorras.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usc.etse.editoresymazmorras.model.ElementoJuego;
import usc.etse.editoresymazmorras.model.ElementoJuegoId;
import usc.etse.editoresymazmorras.model.ElementoMazmorra;
import usc.etse.editoresymazmorras.model.ElementoMazmorraId;

import java.util.List;

public interface ElementoJuegoRepository extends JpaRepository<ElementoJuego, ElementoJuegoId> {

    // Todo el mapa de una mazmorra para un juego.
    List<ElementoJuego> findByIdJuego(Long juego);

    void deleteByIdJuego(Long juego);
}
