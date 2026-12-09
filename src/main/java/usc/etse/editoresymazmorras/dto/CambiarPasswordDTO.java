package usc.etse.editoresymazmorras.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

// Cuerpo de PATCH /usuarios/me/password.
@Schema(description = "Datos para cambiar la contraseña del usuario autenticado.")
public record CambiarPasswordDTO(
        @Schema(description = "Contraseña actual, para confirmar el cambio.", example = "-C0ntrasenhaEj3mplo-")
        @NotBlank String passwordActual,
        @Schema(description = "Nueva contraseña.", example = "-OtraC0ntrasenha-")
        @NotBlank @Size(min = 8, max = 72) String passwordNueva) {
}
