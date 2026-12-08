package usc.etse.editoresymazmorras.dto;

import java.util.List;
import usc.etse.editoresymazmorras.model.EstadoJuego;
import io.swagger.v3.oas.annotations.media.Schema;

//Información de un juego que se envía al usar GET y al acabar los turnos usando PATCH.
@Schema(description = "DTO con todo tipo de datos importantes sobre un juego.")
public record JuegoDetalleDTO(
        @Schema(description = "Identificador del juego.", example = "3")
        Long id,
        @Schema(description = "Identificador de la mazmorra.", example = "4")
        Long mazmorra,
        @Schema(description = "Estado del juego.", example = "JUGANDO")
        EstadoJuego estado,
        @Schema(description = "Jugadores del juego. Lista de elementos del tipo JugadorDTO.")
        List<JugadorDTO> jugadores,
        @Schema(description = "Celdas del juego. Lista de elementos del tipo CeldaJuegoDTO")
        List<CeldaJuegoDTO> celdasjuego) {
}
