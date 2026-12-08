package usc.etse.editoresymazmorras.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usc.etse.editoresymazmorras.model.Juego;

//Repositorio de datos de juegos.
public interface JuegoRepository extends JpaRepository<Juego, Long> {
}
