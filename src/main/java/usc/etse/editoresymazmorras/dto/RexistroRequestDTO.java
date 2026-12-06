package usc.etse.editoresymazmorras.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Cuerpo de POST /auth/rexistro.
public record RexistroRequestDTO(
        @NotBlank @Size(min = 3, max = 32) String username,
        @NotBlank @Email @Size(max = 128) String email,
        @NotBlank @Size(min = 8, max = 72) String password) {
}
