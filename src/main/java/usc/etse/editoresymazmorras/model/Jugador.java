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
    public void setId(JugadorId id){this.id=id;}

    public Integer getSalud() {
        return salud;
    }

    public void setSalud(Integer salud) {
        this.salud = salud;
    }
    public Integer getPosx() {
        return posx;
    }

    public void setPosx(Integer posx) {
        this.posx = posx;
    }
    public Integer getPosy() {
        return posy;
    }

    public void setPosy(Integer posy) {
        this.posy = posy;
    }
    public Integer getPlanta() {
        return planta;
    }

    public void setPlanta(Integer planta) {
        this.planta = planta;
    }
}
