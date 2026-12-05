package usc.etse.editoresymazmorras.controller;

import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
}
