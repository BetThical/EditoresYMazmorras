package usc.etse.editoresymazmorras.controller;

import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import usc.etse.editoresymazmorras.dto.*;
import usc.etse.editoresymazmorras.exception.ProhibidoException;
import usc.etse.editoresymazmorras.service.JuegoService;
import usc.etse.editoresymazmorras.service.UsuarioService;

@RestController
@RequestMapping("/juegos")
@PreAuthorize("hasRole('USER')")
public class JuegoController {

    private final JuegoService juegos;
    private final UsuarioService usuarios;

    public JuegoController(JuegoService juegos, UsuarioService usuarios) {
        this.juegos = juegos;
        this.usuarios = usuarios;
    }

    @PostMapping
    public ResponseEntity<JuegoDetalleDTO> anadirJuego(Authentication auth,
            @RequestBody(required = false) JuegoInicioDTO body) {
        JuegoDetalleDTO creado = juegos.anadirJuego(body, auth.getName());
        return ResponseEntity.created(URI.create("/juegos/" + creado.id())).body(creado);
    }

    @GetMapping("/{idjuego}")
    public ResponseEntity<JuegoDetalleDTO> detalleJugador(@PathVariable Long idjuego) {
        return ResponseEntity.ok(juegos.detalleJuego(idjuego));
    }

    @PatchMapping("/{idjuego}/jugadores/{idjugador}")
    public ResponseEntity<JuegoDetalleDTO> modificarJugador(@PathVariable Long idjuego,
            @PathVariable UUID idjugador, Authentication auth,
            @RequestBody(required = false) JsonNode codigo) {
        // Cada usuario solo puede mover a su propio jugador.
        if (!idjugador.equals(usuarios.exigirUsuario(auth.getName()))) {
            throw new ProhibidoException("Solo puedes controlar tu propio jugador");
        }
        return ResponseEntity.ok(juegos.modificarJugador(codigo, idjuego, idjugador));
    }
}
