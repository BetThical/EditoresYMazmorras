package usc.etse.editoresymazmorras.dto;

import jakarta.validation.constraints.NotBlank;

// Cuerpo de POST /auth/login.
public record LoginRequestDTO(@NotBlank String username, @NotBlank String password) {
}
