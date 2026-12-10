package usc.etse.editoresymazmorras.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usc.etse.editoresymazmorras.exception.NoAutenticadoException;
import usc.etse.editoresymazmorras.exception.NoEncontradoException;
import usc.etse.editoresymazmorras.exception.ProhibidoException;
import usc.etse.editoresymazmorras.model.Usuario;
import usc.etse.editoresymazmorras.repository.UsuarioRepository;

// Resuelve la identidad ya autenticada por Spring Security (subject del JWT)
// al UUID interno que usan mazmorras, votos y partidas y borra usuarios.
@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    //Resuelve el UUID de los usuarios.
    public UUID exigirUsuario(String username) {
        if (username == null || username.isBlank()) {
            throw new NoAutenticadoException("Falta autenticación");
        }
        return usuarios.findByUsername(username)
                .orElseThrow(() -> new NoAutenticadoException("Usuario no autenticado"))
                .getId();
    }

    // Devuelve el username de un UUID (o null si el usuario ya no existe).
    public String usernameDe(UUID usuarioId) {
        return usuarios.findById(usuarioId)
                .map(Usuario::getUsername)
                .orElse(null);
    }

    // Resuelve varios UUID de una vez (evita N+1 al listar mazmorras).
    public Map<UUID, String> usernamesDe(Collection<UUID> usuarioIds) {
        Map<UUID, String> res = new HashMap<>();
        for (Usuario u : usuarios.findAllById(usuarioIds)) {
            res.put(u.getId(), u.getUsername());
        }
        return res;
    }

    //Borra usuarios.
    @Transactional
    public void eliminarUsuario(UUID usuarioId, String username) {
        Usuario u = usuarios.findById(usuarioId)
                .orElseThrow(() -> new NoEncontradoException("No se encontró el usuario a eliminar."));
        if (!u.getUsername().equals(username)) {
            throw new ProhibidoException("Solo puedes eliminar tu propia cuenta");
        }
        usuarios.removeById(usuarioId);
    }
}
