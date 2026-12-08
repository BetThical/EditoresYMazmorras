package usc.etse.editoresymazmorras.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import usc.etse.editoresymazmorras.model.ElementoJuego;
import usc.etse.editoresymazmorras.model.ElementoJuegoId;

import java.util.List;
import java.util.Optional;

//Repositorios de elementos de juegos.
public interface ElementoJuegoRepository extends JpaRepository<ElementoJuego, ElementoJuegoId> {

    // Todo el mapa de una partida.
    List<ElementoJuego> findByJuego(Long juego);

    void deleteByJuego(Long juego);

    // Casilla concreta de una partida (para mover/atacar).
    Optional<ElementoJuego> findByJuegoAndPosxAndPosyAndPlanta(Long juego, Integer posx, Integer posy, Integer planta);

    // Las claves compuestas no admiten @GeneratedValue: el id se pide a la secuencia.
    @Query(value = "SELECT nextval('public.elementojuego_id_seq')", nativeQuery = true)
    Long siguienteId();
}
