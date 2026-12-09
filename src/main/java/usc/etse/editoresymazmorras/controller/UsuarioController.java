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
import usc.etse.editoresymazmorras.dto.UsuarioResumoDTO;
import usc.etse.editoresymazmorras.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// La creación de cuentas vive en /auth/rexistro; aquí se actualiza el apodo
// y se borra la propia cuenta (protegido por JWT).
@Tag(name = "Usuarios", description = "Parte de la API con la edición del apodo y el borrado de la cuenta.")
@RestController
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('USER')")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @Operation(
            summary = "Actualiza tu apodo.",
            description = "Cambia el apodo visible del usuario autenticado. El nombre de usuario usado para iniciar sesión no cambia."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Apodo actualizado con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResumoDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El apodo es inválido (obligatorio, máximo 32 caracteres).",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No autenticado.",
                    content = @Content
            )
    })
    @PatchMapping("/me")
    public UsuarioResumoDTO actualizarPerfil(
            @Parameter(description = "Nuevo apodo, siguiendo el tipo ActualizarPerfilDTO.", required = true)
            @Valid @RequestBody ActualizarPerfilDTO datos, Authentication auth) {
        return usuarios.actualizarNombre(auth.getName(), datos.nombre());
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
