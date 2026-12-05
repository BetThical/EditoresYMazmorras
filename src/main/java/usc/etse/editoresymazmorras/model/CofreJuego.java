package usc.etse.editoresymazmorras.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// Una casilla del mapa (tabla elementomazmorra).
// Clave = mazmorra + coordenadas (x, y, planta); el botín va aparte en cofre.
@Entity
@Table(name = "elementojuego")
@IdClass(ElementoJuegoId.class)
public class CofreJuego {

    @Id
    @Column(name = "id")
    private Long id;

    @Id
    @Column(name = "juego")
    private Long juego;



    // Array de Postgres (varchar(64)[]): necesita el type ARRAY de Hibernate 6.
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "objetos", nullable = false, columnDefinition = "character varying(64)[]")
    private String[] objetos = new String[0];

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

    public String[] getObjetos() {
        return objetos;
    }

    public void setObjetos(String[] objetos) {
        this.objetos = objetos;
    }
}
