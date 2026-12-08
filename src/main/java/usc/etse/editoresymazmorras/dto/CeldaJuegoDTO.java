package usc.etse.editoresymazmorras.dto;

import usc.etse.editoresymazmorras.model.TipoElemento;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

// Una casilla tal como la ve el frontend (objetos solo si es COFRE) para los juegos.
// Se usa para dar información del estado de la partida, tanto al usar GET como al acabar cada turno con PATCH.
@Schema(description = "Datos que pueden tener elementos en celdas de una mazmorra dentro de un juego.")
public record CeldaJuegoDTO(
        @Schema(description = "Identificador de la celda.", example = "5")
        long id,
        @Schema(description = "Salud de la celda (importante si es un enemigo).", example = "20")
        Integer salud,
        @Schema(description = "Posición horizontal de la celda.", example = "2")
        int x,
        @Schema(description = "Posición vertical de la celda.", example = "2")
        int y,
        @Schema(description = "Planta en la que se encuentra la celda.", example = "2")
        int planta,
        @Schema(description = "Tipo de elemento al que se corresponde la celda", example = "MURO")
        TipoElemento tipo,
        @Schema(description = "Objetos que hay en la celda, si es un cofre.", example = "[\"pocion_vida\",\"pocion_fuerza\"]")
        List<String> objetos) {
}
