package usc.etse.editoresymazmorras.dto;

import jakarta.validation.constraints.NotBlank;

// Cuerpo de POST /auth/refresh y /auth/logout.
public record RefreshRequestDTO(@NotBlank String refreshToken) {
}
