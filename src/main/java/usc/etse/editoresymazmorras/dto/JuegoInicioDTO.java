package usc.etse.editoresymazmorras.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Cuerpo de POST /juegos: la mazmorra que se quiere jugar.
// El usuario sale del JWT, no del cuerpo.
@Schema(description = "DTO con la mazmorra en la que se basará un juego. Sirve para inicializar el juego.")
public record JuegoInicioDTO(
        @Schema(description = "Identificador de la mazmorra.", example = "4")
        Long mazmorra) {
}
