package usc.etse.editoresymazmorras.service;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usc.etse.editoresymazmorras.exception.NoAutenticadoException;
import usc.etse.editoresymazmorras.exception.NoEncontradoException;
import usc.etse.editoresymazmorras.exception.ProhibidoException;
import usc.etse.editoresymazmorras.dto.UsuarioResumoDTO;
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

    // Actualiza el apodo visible del usuario autenticado (no cambia el username).
    @Transactional
    public UsuarioResumoDTO actualizarNombre(String username, String nombre) {
        Usuario u = usuarios.findByUsername(username)
                .orElseThrow(() -> new NoAutenticadoException("Usuario no autenticado"));
        u.setNombre(nombre.trim());
        return UsuarioResumoDTO.de(u);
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
