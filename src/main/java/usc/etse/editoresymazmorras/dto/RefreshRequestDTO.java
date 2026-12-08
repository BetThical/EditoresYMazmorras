package usc.etse.editoresymazmorras.dto;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

// Cuerpo de POST /auth/refresh y /auth/logout.
@Schema(description = "DTO con el refresh token para refrescar la sesión.")
public record RefreshRequestDTO(
        @Schema(description = "Token de refresco.")
        @NotBlank String refreshToken) {
}
