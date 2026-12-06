package usc.etse.editoresymazmorras.dto;


import java.util.List;
import java.util.UUID;

public record JuegoDetalleDTO(Long id, Long mazmorra, List<JugadorDTO> jugadores, List<CeldaJuegoDTO> celdasjuego) {

}
