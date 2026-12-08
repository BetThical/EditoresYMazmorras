package usc.etse.editoresymazmorras.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Votar es crear/actualizar "mi voto", no editar el contador a mano.
@Schema(description = "DTO con el valor de un voto (1 o -1).")
public record VotarDTO(
        @Schema(description = "Valor del voto (1 o -1).", example = "1")
        Short valor) {
}
