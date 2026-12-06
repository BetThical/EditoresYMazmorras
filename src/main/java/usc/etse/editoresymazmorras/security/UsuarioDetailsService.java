package usc.etse.editoresymazmorras.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import usc.etse.editoresymazmorras.model.Usuario;
import usc.etse.editoresymazmorras.repository.UsuarioRepository;

// Conecta JPA con Spring Security: el AuthenticationManager llama aquí durante
// /auth/login para comprobar el hash BCrypt y el estado activo del usuario.
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    public UsuarioDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarios.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario non atopado: " + username));

        return User.builder()
                .username(u.getUsername())
                .password(u.getPasswordHash())
                .roles(u.getRoles().toArray(new String[0]))
                .disabled(!u.isActivo())
                .build();
    }
}
