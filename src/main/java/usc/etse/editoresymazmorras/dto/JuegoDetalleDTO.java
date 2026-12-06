package usc.etse.editoresymazmorras.dto;

import java.util.List;
import usc.etse.editoresymazmorras.model.EstadoJuego;

public record JuegoDetalleDTO(Long id, Long mazmorra, EstadoJuego estado, List<JugadorDTO> jugadores,
        List<CeldaJuegoDTO> celdasjuego) {
}
