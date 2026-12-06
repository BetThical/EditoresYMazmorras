package usc.etse.editoresymazmorras.dto;

import java.util.Set;
import java.util.UUID;
import usc.etse.editoresymazmorras.model.Usuario;

// Datos públicos del usuario (nunca el hash de la contraseña).
public record UsuarioResumoDTO(UUID id, String username, String nombre, Set<String> roles) {

    public static UsuarioResumoDTO de(Usuario u) {
        return new UsuarioResumoDTO(u.getId(), u.getUsername(), u.getNombre(), Set.copyOf(u.getRoles()));
    }
}
