package usc.etse.editoresymazmorras.dto;

import usc.etse.editoresymazmorras.model.Juego;
import usc.etse.editoresymazmorras.model.Mazmorra;

import java.util.List;
import java.util.UUID;
public record JuegoDTO(Long id,Long mazmorra) {
    public static JuegoDTO de(Juego j) {
        return new JuegoDTO(j.getId(),j.getMazmorra());
    }
}
