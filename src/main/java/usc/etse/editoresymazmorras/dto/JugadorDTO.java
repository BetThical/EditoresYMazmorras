package usc.etse.editoresymazmorras.dto;

import java.util.UUID;
import usc.etse.editoresymazmorras.model.Jugador;
import io.swagger.v3.oas.annotations.media.Schema;

// Estado de un jugador dentro de una partida tal como lo ve el frontend.
@Schema(description = "Datos de un jugador en un determinado juego.")
public record JugadorDTO(
        @Schema(description = "Identificador del usuario.", example = "17404e5a-fdce-411a-8362-83bcb6ef3a67")
        UUID usuario,
        @Schema(description = "Identificador del juego.", example = "3")
        Long juego,
        @Schema(description = "Salud del jugador.", example = "20")
        Integer salud,
        @Schema(description = "Salud máxima del jugador.", example = "20")
        Integer saludmax,
        @Schema(description = "Ataque del jugador.", example = "1")
        Integer ataque,
        @Schema(description = "Defensa del jugador.", example = "0")
        Integer defensa,
        @Schema(description = "Posición horizontal del jugador.", example = "2")
        Integer posx,
        @Schema(description = "Posición vertical del jugador.", example = "2")
        Integer posy,
        @Schema(description = "Planta en la que se encuentra el jugador.", example = "2")
        Integer planta) {

    public static JugadorDTO de(Jugador j) {
        return new JugadorDTO(j.getId().getUsuario(), j.getId().getJuego(), j.getSalud(),
                j.getSaludmax(), j.getAtaque(), j.getDefensa(), j.getPosx(), j.getPosy(),
                j.getPlanta());
    }
}
