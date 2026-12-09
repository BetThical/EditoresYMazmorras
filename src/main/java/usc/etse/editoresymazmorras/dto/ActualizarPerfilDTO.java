package usc.etse.editoresymazmorras.dto;

import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

// Cuerpo de PATCH /usuarios/me. Los campos ausentes o null no se modifican.
@Schema(description = "Datos para actualizar el perfil. Los campos que no se envían no se modifican.")
public record ActualizarPerfilDTO(
        @Schema(description = "Nuevo nombre de usuario. Si cambia, se emiten tokens nuevos.", example = "Xabi777")
        @Size(min = 3, max = 32) String username,
        @Schema(description = "Nuevo apodo visible. Si se envía vacío, se vuelve a usar el nombre de usuario.", example = "Xabi")
        @Size(max = 32) String nombre) {
}
