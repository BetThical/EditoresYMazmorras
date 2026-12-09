package usc.etse.editoresymazmorras.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import usc.etse.editoresymazmorras.dto.*;
import usc.etse.editoresymazmorras.exception.ProhibidoException;
import usc.etse.editoresymazmorras.service.JuegoService;
import usc.etse.editoresymazmorras.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Juegos", description = "Operaciones para jugar y gestionar las partidas.")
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

    @Operation(
            summary = "Crear un juego.",
            description = "Usa los datos de autenticación y la mazmorra especificada en el JuegoInicioDTO del cuerpo para crear un juego."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Juego creado con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = JuegoDetalleDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los datos del juego son inválidos.",
                    content = @Content
            )
    })
    @PostMapping
    public ResponseEntity<JuegoDetalleDTO> anadirJuego(
            Authentication auth,
            @Parameter(description = "Datos necesarios para crear un juego, siguiendo el tipo JuegoInicioDTO", required = true)
            @RequestBody(required = false) JuegoInicioDTO body) {
        JuegoDetalleDTO creado = juegos.anadirJuego(body, auth.getName());
        return ResponseEntity.created(URI.create("/juegos/" + creado.id())).body(creado);
    }

    @Operation(
            summary = "Devuelve datos de un juego.",
            description = "Usa el identificador del juego en el path de la URL para devolver datos de ese juego."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Datos del juego devueltos con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = JuegoDetalleDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Juego no encontrado.",
                    content = @Content
            )
    })
    @GetMapping("/{idjuego}")
    public ResponseEntity<JuegoDetalleDTO> detalleJuego(
            @Parameter(description = "ID del juego.", example = "3", required = true)
            @PathVariable Long idjuego) {
        return ResponseEntity.ok(juegos.detalleJuego(idjuego));
    }

    @Operation(
            summary = "Realizar una acción.",
            description = "Usa el nodo JSON (una cadena de caracteres con el valor de la acción) pasado como argumento para modificar la última acción intentada del jugador, con lo cual se lleva a cabo la acción."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Acción del juego realizada con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = JuegoDetalleDTO.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "No se puede realizar una acción con un jugador distinto al suyo.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El código de la acción es inválido.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Juego o jugador no encontrado.",
                    content = @Content
            )
    })
    @PatchMapping("/{idjuego}/jugadores/{idjugador}")
    public ResponseEntity<JuegoDetalleDTO> modificarJugador(
            @Parameter(description = "ID del juego.", example = "3", required = true)
            @PathVariable Long idjuego,
            @Parameter(description = "ID del usuario del jugador.", example = "17404e5a-fdce-411a-8362-83bcb6ef3a67", required = true)
            @PathVariable UUID idjugador, Authentication auth,
            @Parameter(description = "Acción a realizar.", example = "MOVU", required = true)
            @RequestBody(required = false) JsonNode codigo) {
        // Cada usuario solo puede mover a su propio jugador.
        if (!idjugador.equals(usuarios.exigirUsuario(auth.getName()))) {
            throw new ProhibidoException("Solo puedes controlar tu propio jugador");
        }
        return ResponseEntity.ok(juegos.modificarJugador(codigo, idjuego, idjugador));
    }

    @Operation(
            summary = "Devuelve datos de los juegos.",
            description = "Devuelve una lista con los juegos disponibles para el usuario."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Datos de los juegos devueltos con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = List.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Las credenciales son inválidas.",
                    content = @Content
            )
    })
    @GetMapping
    public List<JuegoDTO> listaJuegos(Authentication auth) {
        UUID usuario=usuarios.exigirUsuario(auth.getName());
        return juegos.listaJuegos(usuario);
    }

    @Operation(
            summary = "Elimina un juego.",
            description = "Usa el identificador del juego en el path de la URL y los datos de la autenticación para eliminar un juego."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Juego eliminado con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = JuegoDetalleDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Juego no encontrado.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Las credenciales son inválidas.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Se intentó eliminar un juego de otro usuario.",
                    content = @Content
            )
    })
    @DeleteMapping("/{idjuego}")
    public ResponseEntity<Void> eliminarJuego(
            Authentication auth,
            @Parameter(description = "ID del juego.", example = "3", required = true)
            @PathVariable Long idjuego) {
        juegos.eliminarJuego(idjuego,usuarios.exigirUsuario(auth.getName()));
        return ResponseEntity.noContent().build();
    }
}
