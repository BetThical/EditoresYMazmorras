package usc.etse.editoresymazmorras.dto;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

// Cuerpo de POST /auth/login.
@Schema(description = "Datos necesarios para iniciar sesión.")
public record LoginRequestDTO(
        @Schema(description = "Nombre de usuario.", example = "Xabi777")
        @NotBlank String username,
        @Schema(description = "Contraseña.", example = "-C0ntrasenhaEj3mplo-")
        @NotBlank String password) {
}
