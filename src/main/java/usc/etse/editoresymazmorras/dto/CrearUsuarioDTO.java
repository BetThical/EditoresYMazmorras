package usc.etse.editoresymazmorras.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Cuerpo de POST /usuarios: solo el nombre; el id lo genera el servidor.
@Schema(description = "DTO con el nombre de un usuario para la creación del mismo.")
public record CrearUsuarioDTO(
        @Schema(description = "Nombre del usuario.", example = "Xabi777")
        String nombre) {
}
