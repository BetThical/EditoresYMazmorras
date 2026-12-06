package usc.etse.editoresymazmorras.controller;

import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import usc.etse.editoresymazmorras.dto.*;
import usc.etse.editoresymazmorras.service.JuegoService;

@RestController
@RequestMapping("/juegos")
public class JuegoController {

    private final JuegoService juegos;

    public JuegoController(JuegoService juegos) {
        this.juegos = juegos;
    }

    @PostMapping
    public ResponseEntity<JuegoDetalleDTO> anadirJuego(@RequestBody(required = false) JuegoInicioDTO body) {
        JuegoDetalleDTO creado = juegos.anadirJuego(body);
        return ResponseEntity.created(URI.create("/juegos/" + creado.id())).body(creado);
    }

    @GetMapping("/{idjuego}")
    public ResponseEntity<JuegoDetalleDTO> detalleJugador(@PathVariable Long idjuego) {
        return ResponseEntity.ok(juegos.detalleJuego(idjuego));
    }

    @PatchMapping("/{idjuego}/jugadores/{idjugador}")
    public ResponseEntity<JuegoDetalleDTO> modificarJugador(@PathVariable Long idjuego,
            @PathVariable UUID idjugador,
            @RequestBody(required = false) JsonNode codigo) {
        return ResponseEntity.ok(juegos.modificarJugador(codigo, idjuego, idjugador));
    }
}
