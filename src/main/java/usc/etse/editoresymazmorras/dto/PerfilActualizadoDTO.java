package usc.etse.editoresymazmorras.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Respuesta de PATCH /usuarios/me. `tokens` solo viene si cambió el username:
// el subject del JWT anterior deja de ser válido y hay que renovar la sesión.
@Schema(description = "Resultado de actualizar el perfil. `tokens` solo está presente si cambió el nombre de usuario.")
public record PerfilActualizadoDTO(
        @Schema(description = "Datos actualizados del usuario.")
        UsuarioResumoDTO usuario,
        @Schema(description = "Tokens nuevos; solo si cambió el nombre de usuario.")
        TokenResponseDTO tokens) {
}
