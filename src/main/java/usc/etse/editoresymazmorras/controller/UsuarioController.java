package usc.etse.editoresymazmorras.controller;

import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import usc.etse.editoresymazmorras.dto.MazmorraDetalleDTO;
import usc.etse.editoresymazmorras.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// La creación de cuentas vive en /auth/rexistro; aquí solo queda el borrado
// de la propia cuenta (protegido por JWT).
@Tag(name = "Usuarios", description = "Parte de la API con el borrado de la cuenta.")
@RestController
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('USER')")
public class UsuarioController {

    private final UsuarioService usuarios;

    public UsuarioController(UsuarioService usuarios) {
        this.usuarios = usuarios;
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
