package usc.etse.editoresymazmorras.dto;
import usc.etse.editoresymazmorras.model.Juego;
import usc.etse.editoresymazmorras.model.Jugador;
import usc.etse.editoresymazmorras.model.JugadorId;
import usc.etse.editoresymazmorras.model.Mazmorra;

import java.util.List;
import java.util.UUID;
public record JugadorDTO(JugadorId id, Integer salud, Integer posx, Integer posy, Integer planta) {
    public static JugadorDTO de(Jugador j) {
        return new JugadorDTO(j.getId(),j.getSalud(), j.getPosx(),j.getPosy(),j.getPlanta());
    }
}
