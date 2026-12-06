package usc.etse.editoresymazmorras.dto;

import java.util.UUID;
import usc.etse.editoresymazmorras.model.Jugador;

// Estado de un jugador dentro de una partida tal como lo ve el frontend.
public record JugadorDTO(UUID usuario, Long juego, Integer salud, Integer saludmax, Integer ataque,
        Integer defensa, Integer posx, Integer posy, Integer planta) {

    public static JugadorDTO de(Jugador j) {
        return new JugadorDTO(j.getId().getUsuario(), j.getId().getJuego(), j.getSalud(),
                j.getSaludmax(), j.getAtaque(), j.getDefensa(), j.getPosx(), j.getPosy(),
                j.getPlanta());
    }
}
