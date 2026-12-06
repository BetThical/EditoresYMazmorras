package usc.etse.editoresymazmorras.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

// Estado de un jugador dentro de una partida (tabla jugador).
// PK compuesta: (usuario, juego) -> un jugador por partida.
@Entity
@Table(name = "jugador")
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
    @Column(name = "saludmax", nullable = false)
    private Integer saludmax;
    @Column(name = "ataque", nullable = false)
    private Integer ataque;
    @Column(name = "defensa", nullable = false)
    private Integer defensa;
    @Column(name = "ultimaaccionintentada", nullable = false, length = 64)
    @Enumerated(EnumType.STRING)
    private TipoAccion ultimaaccionintentada;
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

    public Integer getSaludmax() {
        return saludmax;
    }

    public void setSaludmax(Integer saludmax) {
        this.saludmax = saludmax;
    }

    public Integer getAtaque() {
        return ataque;
    }

    public void setAtaque(Integer ataque) {
        this.ataque = ataque;
    }

    public Integer getDefensa() {
        return defensa;
    }

    public void setDefensa(Integer defensa) {
        this.defensa = defensa;
    }

    public TipoAccion getUltimaaccionintentada() {
        return ultimaaccionintentada;
    }

    public void setUltimaaccionintentada(TipoAccion ultimaaccionintentada) {
        this.ultimaaccionintentada = ultimaaccionintentada;
    }
}
