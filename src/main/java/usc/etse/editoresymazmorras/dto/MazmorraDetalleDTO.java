package usc.etse.editoresymazmorras.dto;

import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.media.Schema;

// Detalle completo: cabecera + mapa entero para pintar el editor.
@Schema(description = "Todo tipo de datos importantes sobre una mazmorra.")
public record MazmorraDetalleDTO(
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
        @Schema(description = "Celdas de la mazmorra. Lista de elementos del tipo CeldaDTO")
        List<CeldaDTO> celdas) {
}
