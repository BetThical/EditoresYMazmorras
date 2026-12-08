package usc.etse.editoresymazmorras.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import usc.etse.editoresymazmorras.model.Jugador;
import usc.etse.editoresymazmorras.model.JugadorId;

import java.util.List;

//Repositorio de jugadores.
public interface JugadorRepository extends JpaRepository<Jugador, JugadorId> {

    // Jugadores de una partida (su id es la PK compuesta usuario+juego).
    @Query("SELECT j FROM Jugador j WHERE j.id.juego = :juego")
    List<Jugador> buscarPorJuego(@Param("juego") Long juego);
}
