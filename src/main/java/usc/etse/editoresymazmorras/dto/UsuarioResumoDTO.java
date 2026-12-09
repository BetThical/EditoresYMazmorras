package usc.etse.editoresymazmorras.dto;

import java.util.Set;
import java.util.UUID;
import usc.etse.editoresymazmorras.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

// Datos públicos del usuario (nunca el hash de la contraseña).
@Schema(description = "Datos públicos de un usuario.")
public record UsuarioResumoDTO(
        @Schema(description = "Identificador del usuario.", example = "17404e5a-fdce-411a-8362-83bcb6ef3a67")
        UUID id,
        @Schema(description = "Nombre de usuario (identidad única para iniciar sesión).", example = "Xabi777")
        String username,
        @Schema(description = "Apodo visible en la aplicación.", example = "Xabi")
        String nombre,
        @Schema(description = "Roles de autorización del usuario.", example = "[\"USER\"]")
        Set<String> roles) {

    public static UsuarioResumoDTO de(Usuario u) {
        return new UsuarioResumoDTO(u.getId(), u.getUsername(), u.getNombre(), Set.copyOf(u.getRoles()));
    }
}
