package usc.etse.editoresymazmorras.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

// PK compuesta de casilla y cofre: (mazmorra, x, y, planta).
// @Embeddable = se incrusta como id en ambas entidades; equals/hashCode para identidad.
@Embeddable
public class ElementoJuegoId implements Serializable {

    @Column(name = "id")
    private Long id;

    @Column(name = "juego")
    private Long juego;

    public ElementoJuegoId() {
    }

    public ElementoJuegoId(Long id, Long juego) {
        this.id = id;
        this.juego = juego;
    }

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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ElementoJuegoId that)) {
            return false;
        }
        return Objects.equals(id, that.id) && Objects.equals(juego, that.juego);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id,juego);
    }
}
