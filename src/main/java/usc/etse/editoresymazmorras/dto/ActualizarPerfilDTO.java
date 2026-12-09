package usc.etse.editoresymazmorras.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

// Cuerpo de PATCH /usuarios/me: solo el apodo visible.
@Schema(description = "Datos para actualizar el apodo del usuario autenticado.")
public record ActualizarPerfilDTO(
        @Schema(description = "Nuevo apodo visible en la aplicación.", example = "Xabi")
        @NotBlank @Size(max = 32) String nombre) {
}
