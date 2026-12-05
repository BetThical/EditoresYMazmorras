package usc.etse.editoresymazmorras.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usc.etse.editoresymazmorras.model.Jugador;
import usc.etse.editoresymazmorras.model.JugadorId;


public interface JugadorRepository extends JpaRepository<Jugador, JugadorId> {

}
