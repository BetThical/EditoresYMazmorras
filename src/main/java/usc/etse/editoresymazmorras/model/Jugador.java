package usc.etse.editoresymazmorras.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;

import java.util.UUID;

public class Jugador {
    @EmbeddedId
    private JugadorId id;
    @Column(name = "salud", nullable = false)
    private Integer salud;
    private Integer posx;
    private Integer posy;
    private Integer planta;
    public JugadorId getId() {
        return id;
    }
    public Long getSalud() {
        return id;
    }
}
