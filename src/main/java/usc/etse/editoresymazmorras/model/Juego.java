package usc.etse.editoresymazmorras.model;

import jakarta.persistence.*;

//Clase del modelo que describe las entidades de juegos.
@Entity
@Table(name = "juego")
public class Juego {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "mazmorra", nullable = false)
    private Long mazmorra;
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Long getMazmorra() {
        return mazmorra;
    }
    public void setMazmorra(Long mazmorra) {
        this.mazmorra = mazmorra;
    }
}
