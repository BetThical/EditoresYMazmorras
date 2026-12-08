package usc.etse.editoresymazmorras.dto;

import usc.etse.editoresymazmorras.model.Juego;
import io.swagger.v3.oas.annotations.media.Schema;

//Información del juego que se envía al ver la lista de estos.
@Schema(description = "DTO con los datos de una entidad de un juego.")
public record JuegoDTO(
        @Schema(description = "Identificador del juego.", example = "3")
        Long id,
        @Schema(description = "Identificador de la mazmorra.", example = "4")
        Long mazmorra) {
    public static JuegoDTO de(Juego j) {
        return new JuegoDTO(j.getId(),j.getMazmorra());
    }
}
