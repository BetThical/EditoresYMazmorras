package usc.etse.editoresymazmorras.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;

import java.util.UUID;

public class Jugador {
    @EmbeddedId
    private JugadorId id;
    @Column(name = "salud", nullable = false)
    private Integer salud;
    @Column(name = "posx", nullable = false)
    private Integer posx;
    @Column(name = "posy", nullable = false)
    private Integer posy;
    @Column(name = "planta", nullable = false)
    private Integer planta;
    public JugadorId getId() {
        return id;
    }
    public Integer getSalud() {
        return salud;
    }
}
