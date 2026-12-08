package usc.etse.editoresymazmorras.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

// PK compuesta de jugadores: (ID del usuario y del juego).
// @Embeddable = se incrusta como id en ambas entidades; equals/hashCode para identidad.
@Embeddable
public class JugadorId implements Serializable {
    @Column(name = "usuario")
    private UUID usuario;

    @Column(name = "juego")
    private Long juego;

    public JugadorId() {
    }

    public JugadorId(UUID usuario, Long juego) {
        this.usuario = usuario;
        this.juego = juego;
    }

    public UUID getUsuario() {
        return usuario;
    }

    public void setUsuario(UUID usuario) {
        this.usuario = usuario;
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
        if (!(o instanceof JugadorId that)) {
            return false;
        }
        return Objects.equals(usuario, that.usuario) && Objects.equals(juego, that.juego);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuario, juego);
    }
}
