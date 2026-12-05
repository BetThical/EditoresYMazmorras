package usc.etse.editoresymazmorras.controller;

import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import usc.etse.editoresymazmorras.dto.*;
import usc.etse.editoresymazmorras.service.JuegoService;
import usc.etse.editoresymazmorras.service.MazmorraService;

@RestController
@RequestMapping("/juegos")
public class JuegoController {
    private final JuegoService juegos;
    public JuegoController(JuegoService juegos) {
        this.juegos = juegos;
    }
    @PostMapping
    public ResponseEntity<JuegoDTO> anadirJuego(@RequestBody(required = false) JuegoInicioDTO body) {
        JuegoDTO creado = juegos.anadirJuego(body);
        return ResponseEntity.created(URI.create("/juegos/" + creado.id())).body(creado);
    }
    @PatchMapping("/{idjuego}/jugadores/{idjugador}")
    public ResponseEntity<JugadorDTO> anadirJuego(@RequestBody(required = false) JuegoInicioDTO body) {
        JuegoDTO creado = juegos.anadirJuego(body);
        return ResponseEntity.created(URI.create("/juegos/" + creado.id())).body(creado);
    }
}
