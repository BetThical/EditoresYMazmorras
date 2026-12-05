package usc.etse.editoresymazmorras.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public class JugadorId implements Serializable {
    @Column(name = "usuario")
    private UUID usuario;

    @Column(name = "juego")
    private Long juego;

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
}
