package usc.etse.editoresymazmorras.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import usc.etse.editoresymazmorras.dto.ActualizarPerfilDTO;
import usc.etse.editoresymazmorras.dto.CambiarPasswordDTO;
import usc.etse.editoresymazmorras.dto.PerfilActualizadoDTO;
import usc.etse.editoresymazmorras.dto.TokenResponseDTO;
import usc.etse.editoresymazmorras.service.AuthService;
import usc.etse.editoresymazmorras.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// La creación de cuentas vive en /auth/rexistro; aquí se edita el perfil
// (usuario, apodo y contraseña) y se borra la propia cuenta (protegido por JWT).
@Tag(name = "Usuarios", description = "Parte de la API con la edición del perfil y el borrado de la cuenta.")
@RestController
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('USER')")
public class UsuarioController {

    private final UsuarioService usuarios;
    private final AuthService auth;

    public UsuarioController(UsuarioService usuarios, AuthService auth) {
        this.usuarios = usuarios;
        this.auth = auth;
    }

    @Operation(
            summary = "Actualiza tu perfil.",
            description = "Cambia el nombre de usuario y/o el apodo del usuario autenticado. "
                    + "Si cambia el nombre de usuario, la respuesta incluye tokens nuevos porque el anterior deja de ser válido."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Perfil actualizado con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = PerfilActualizadoDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los datos son inválidos o el nombre de usuario ya está en uso.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No autenticado.",
                    content = @Content
            )
    })
    @PatchMapping("/me")
    public PerfilActualizadoDTO actualizarPerfil(
            @Parameter(description = "Nuevos datos del perfil, siguiendo el tipo ActualizarPerfilDTO.", required = true)
            @Valid @RequestBody ActualizarPerfilDTO datos, Authentication auth) {
        return this.auth.actualizarPerfil(auth.getName(), datos);
    }

    @Operation(
            summary = "Cambia tu contraseña.",
            description = "Comprueba la contraseña actual, guarda la nueva y cierra el resto de sesiones. "
                    + "Devuelve tokens nuevos para mantener esta sesión."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Contraseña actualizada con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TokenResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "La contraseña actual no es correcta o la nueva no es válida.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No autenticado.",
                    content = @Content
            )
    })
    @PatchMapping("/me/password")
    public TokenResponseDTO cambiarPassword(
            @Parameter(description = "Contraseña actual y nueva, siguiendo el tipo CambiarPasswordDTO.", required = true)
            @Valid @RequestBody CambiarPasswordDTO datos, Authentication auth) {
        return this.auth.cambiarPassword(auth.getName(), datos);
    }

    @Operation(
            summary = "Borra un usuario.",
            description = "Usa el identificador del usuario para eliminar los datos de este."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Usuario eliminado con éxito.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "No puede eliminar un usuario distinto del suyo.",
                    content = @Content
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @Parameter(description = "ID del usuario.", example = "17404e5a-fdce-411a-8362-83bcb6ef3a67", required = true)
            @PathVariable UUID id, Authentication auth) {
        usuarios.eliminarUsuario(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
