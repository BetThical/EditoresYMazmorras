package usc.etse.editoresymazmorras.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Respuesta de /auth/login y /auth/refresh.
// `token` es el access token JWT; `refreshToken` es opaco y se guarda en BD.
@Schema(description = "DTO con el nuevo token de acceso y el de refresco.")
public record TokenResponseDTO(
        @Schema(description = "Token de acceso.")
        String token,
        @Schema(description = "Token de refresco.")
        String refreshToken) {
}
