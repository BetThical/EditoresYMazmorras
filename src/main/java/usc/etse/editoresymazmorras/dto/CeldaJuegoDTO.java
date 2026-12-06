package usc.etse.editoresymazmorras.dto;

import usc.etse.editoresymazmorras.model.TipoElemento;

import java.util.List;

// Una casilla tal como la ve el frontend (objetos solo si es COFRE).
// Se usa tanto para leer el mapa (GET) como para guardarlo (PUT): mismo formato ida y vuelta.
public record CeldaJuegoDTO(long id, Integer salud, int x, int y, int planta, TipoElemento tipo, List<String> objetos) {
}
