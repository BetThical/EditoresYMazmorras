package usc.etse.editoresymazmorras.dto;

import java.util.UUID;
import usc.etse.editoresymazmorras.model.Mazmorra;
import io.swagger.v3.oas.annotations.media.Schema;

// Cabecera de mazmorra sin mapa: respuestas de crear y votar.
@Schema(description = "DTO con los datos de una entidad de una mazmorra.")
public record MazmorraDTO(
        @Schema(description = "Identificador de la mazmorra.", example = "3")
        Long id,
        @Schema(description = "Nombre de la mazmorra.", example = "MazmorraEspiral")
        String nombre,
        @Schema(description = "Upvotes de la mazmorra.", example = "7")
        long upvotes,
        @Schema(description = "Downvotes de la mazmorra.", example = "7")
        long downvotes,
        @Schema(description = "Identificador del creador de la mazmorra.", example = "17404e5a-fdce-411a-8362-83bcb6ef3a67")
        UUID creador,
        @Schema(description = "Nombre de usuario del creador.", example = "Xabi777")
        String creadorUsername) {

    public static MazmorraDTO de(Mazmorra m) {
        return de(m, null);
    }

    public static MazmorraDTO de(Mazmorra m, String creadorUsername) {
        return new MazmorraDTO(m.getId(), m.getNombre(), m.getUpvotes(), m.getDownvotes(), m.getCreador(),
                creadorUsername);
    }
}
