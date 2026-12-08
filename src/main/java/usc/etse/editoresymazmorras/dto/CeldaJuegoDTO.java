package usc.etse.editoresymazmorras.dto;

import usc.etse.editoresymazmorras.model.TipoElemento;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

// Una casilla tal como la ve el frontend (objetos solo si es COFRE).
// Se usa tanto para leer el mapa (GET) como para guardarlo (PUT): mismo formato ida y vuelta.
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
