package usc.etse.editoresymazmorras.dto;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

// Payload de guardado del editor: reemplaza el mapa entero (bulk, más simple que celda a celda).
@Schema(description = "DTO con la información de las celdas de toda la mazmorra para editarla.")
public record GuardarMapaDTO(
        @Schema(description = "Celdas de la mazmorra. Lista de elementos de tipo CeldaDTO.")
        List<CeldaDTO> celdas) {
}
