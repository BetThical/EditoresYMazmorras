package usc.etse.editoresymazmorras.dto;

// Cuerpo de POST /juegos: la mazmorra que se quiere jugar.
// El usuario sale del JWT, no del cuerpo.
public record JuegoInicioDTO(Long mazmorra) {
}
