package usc.etse.editoresymazmorras.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Cuerpo de POST /mazmorras: solo el nombre de la nueva mazmorra.
@Schema(description = "DTO con el nombre de una mazmorra para la creación de la misma.")
public record CrearMazmorraDTO(
        @Schema(description = "Nombre de la mazmorra.", example = "MazmorraEspiral")
        String nombre) {
}
