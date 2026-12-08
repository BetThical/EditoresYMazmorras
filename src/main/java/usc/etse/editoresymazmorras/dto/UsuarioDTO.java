package usc.etse.editoresymazmorras.dto;

import java.util.UUID;
import usc.etse.editoresymazmorras.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

// Usuario tal como lo ve el frontend (nunca la entidad ni el id de escritura del cliente).
@Schema(description = "Datos de un usuario para el frontend.")
public record UsuarioDTO(
        @Schema(description = "Identificador del usuario.", example = "17404e5a-fdce-411a-8362-83bcb6ef3a67")
        UUID id,
        @Schema(description = "Apodo.", example = "Xabi")
        String nombre) {

    public static UsuarioDTO de(Usuario u) {
        return new UsuarioDTO(u.getId(), u.getNombre());
    }
}
