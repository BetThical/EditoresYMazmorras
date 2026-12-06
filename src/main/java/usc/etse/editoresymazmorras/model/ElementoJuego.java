package usc.etse.editoresymazmorras.model;

import jakarta.persistence.*;

// Una casilla del mapa de una partida (tabla elementojuego).
// PK compuesta (id, juego): el id sale de la secuencia elementojuego_id_seq
// y se asigna en el servicio (las claves compuestas no admiten @GeneratedValue).
@Entity
@Table(name = "elementojuego")
@IdClass(ElementoJuegoId.class)
public class ElementoJuego {

    @Id
    @Column(name = "id")
    private Long id;

    @Id
    @Column(name = "juego")
    private Long juego;

    // Se persiste como varchar gracias a STRING (respeta el varchar(64) de la BD).
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 64)
    private TipoElemento tipo;

    @Column(name = "salud", nullable = false)
    private Integer salud;
    @Column(name = "posx", nullable = false)
    private Integer posx;
    @Column(name = "posy", nullable = false)
    private Integer posy;
    @Column(name = "planta", nullable = false)
    private Integer planta;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getJuego() {
        return juego;
    }

    public void setJuego(Long juego) {
        this.juego = juego;
    }

    public TipoElemento getTipo() {
        return tipo;
    }

    public void setTipo(TipoElemento tipo) {
        this.tipo = tipo;
    }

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
