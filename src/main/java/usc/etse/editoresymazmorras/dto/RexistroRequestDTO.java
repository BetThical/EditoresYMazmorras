package usc.etse.editoresymazmorras.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

// Cuerpo de POST /auth/rexistro.
@Schema(description = "Datos necesarios para registrarse.")
public record RexistroRequestDTO(
        @Schema(description = "Nombre de usuario.", example = "Xabi777")
        @NotBlank @Size(min = 3, max = 32) String username,
        @Schema(description = "Correo electrónico.", example = "example@gmail.com")
        @NotBlank @Email @Size(max = 128) String email,
        @Schema(description = "Contraseña.", example = "-C0ntrasenhaEj3mplo-")
        @NotBlank @Size(min = 8, max = 72) String password) {
}
