package usc.etse.editoresymazmorras.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

// Refresh token opaco y de larga duración. Se guarda en BD para poder
// revocarlo (logout) y rotarlo en cada /auth/refresh.
@Entity
@Table(name = "refresh_token")
public class RefreshToken {

    @Id
    @Column(name = "token", nullable = false, length = 36)
    private String token;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "data_expiracion", nullable = false, columnDefinition = "timestamp with time zone")
    private Instant dataExpiracion;

    @Column(name = "revogado", nullable = false)
    private boolean revogado = false;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Instant getDataExpiracion() {
        return dataExpiracion;
    }

    public void setDataExpiracion(Instant dataExpiracion) {
        this.dataExpiracion = dataExpiracion;
    }

    public boolean isRevogado() {
        return revogado;
    }

    public void setRevogado(boolean revogado) {
        this.revogado = revogado;
    }
}
