package usc.etse.editoresymazmorras.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usc.etse.editoresymazmorras.dto.LoginRequestDTO;
import usc.etse.editoresymazmorras.dto.RexistroRequestDTO;
import usc.etse.editoresymazmorras.dto.TokenResponseDTO;
import usc.etse.editoresymazmorras.dto.UsuarioResumoDTO;
import usc.etse.editoresymazmorras.model.RefreshToken;
import usc.etse.editoresymazmorras.model.Usuario;
import usc.etse.editoresymazmorras.repository.RefreshTokenRepository;
import usc.etse.editoresymazmorras.repository.UsuarioRepository;
import usc.etse.editoresymazmorras.security.JwtService;

// Registro, login, refresco y logout. El access token es un JWT de 1 hora;
// el refresh token es opaco, dura 7 días y rota en cada uso.
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokens;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    //Constructor.
    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService,
            RefreshTokenRepository refreshTokens, UsuarioRepository usuarios,
            PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    //Registra a un usuario.
    @Transactional
    public UsuarioResumoDTO registrar(RexistroRequestDTO datos) {
        String username = datos.username().trim();
        // El apodo es opcional: si no se indica (o viene vacío), se usa el username.
        String nombre = datos.nombre() == null ? "" : datos.nombre().trim();
        if (nombre.isEmpty()) {
            nombre = username;
        }
        String email = datos.email().trim().toLowerCase(Locale.ROOT);

        //Hay algunos campos que deben ser únicos.
        if (usuarios.existsByUsername(username)) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso");
        }
        if (usuarios.existsByEmail(email)) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        //Guardamos el usuario.
        Usuario nuevo = new Usuario();
        nuevo.setId(UUID.randomUUID());
        nuevo.setUsername(username);
        nuevo.setNombre(nombre);
        nuevo.setEmail(email);
        nuevo.setPasswordHash(passwordEncoder.encode(datos.password()));
        nuevo.setRoles(new HashSet<>(Set.of("USER")));
        nuevo.setActivo(true);
        return UsuarioResumoDTO.de(usuarios.save(nuevo));
    }

    //Inicia sesión.
    @Transactional
    public TokenResponseDTO login(LoginRequestDTO credenciales) {
        // AuthenticationManager -> UsuarioDetailsService + BCrypt + usuario activo.
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(credenciales.username(),
                        credenciales.password()));

        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .toList();

        //Creamos y devolvemos los tokens de acceso y de refresco.
        String token = jwtService.generateToken(auth.getName(), roles);
        String refreshToken = generarRefreshToken(auth.getName());
        return new TokenResponseDTO(token, refreshToken);
    }

    //Refresca la sesión.
    @Transactional
    public TokenResponseDTO refresh(String refreshTokenRecibido) {
        RefreshToken rt = refreshTokens.findByTokenAndRevogadoFalse(refreshTokenRecibido)
                .orElseThrow(() -> new BadCredentialsException("Refresh token inválido o revogado"));

        if (rt.getDataExpiracion().isBefore(Instant.now())) {
            refreshTokens.delete(rt);
            throw new BadCredentialsException("El refresh token ha caducado. Inicia sesión de nuevo.");
        }

        // Rotación: el token usado queda revocado y se emite uno nuevo.
        rt.setRevogado(true);
        refreshTokens.save(rt);

        Usuario usuario = rt.getUsuario();
        String token = jwtService.generateToken(usuario.getUsername(),
                List.copyOf(usuario.getRoles()));
        String nuevoRefresh = generarRefreshToken(usuario.getUsername());
        return new TokenResponseDTO(token, nuevoRefresh);
    }

    //Cierra la sesión.
    @Transactional
    public void logout(String refreshTokenRecibido) {
        //Se revoca el token.
        refreshTokens.findByTokenAndRevogadoFalse(refreshTokenRecibido)
                .ifPresent(rt -> {
                    rt.setRevogado(true);
                    refreshTokens.save(rt);
                });
    }

    //Devuelve los datos del usuario propio.
    @Transactional(readOnly = true)
    public UsuarioResumoDTO me(String username) {
        Usuario u = usuarios.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Usuario no autenticado"));
        return UsuarioResumoDTO.de(u);
    }

    //Genera el token de refresco.
    private String generarRefreshToken(String username) {
        //Busca al usuario.
        Usuario usuario = usuarios.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

        //Establece los datos del token y lo devuelve.
        RefreshToken rt = new RefreshToken();
        rt.setToken(UUID.randomUUID().toString());
        rt.setUsuario(usuario);
        rt.setDataExpiracion(Instant.now().plus(7, ChronoUnit.DAYS));
        rt.setRevogado(false);
        return refreshTokens.save(rt).getToken();
    }
}
