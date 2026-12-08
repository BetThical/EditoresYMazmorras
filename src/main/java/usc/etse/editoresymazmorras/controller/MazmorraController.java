package usc.etse.editoresymazmorras.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import usc.etse.editoresymazmorras.dto.*;
import usc.etse.editoresymazmorras.service.MazmorraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

// Capa HTTP: recibe DTOs, delega en el servicio y devuelve DTOs.
// El usuario autenticado llega en el Authentication que rellena Spring Security
// a partir del JWT (subject = username).
@Tag(name = "Mazmorras", description = "Operaciones para gestionar las mazmorras y sus mapas.")
@RestController
@RequestMapping("/mazmorras")
@PreAuthorize("hasRole('USER')")
public class MazmorraController {

    private final MazmorraService mazmorras;

    public MazmorraController(MazmorraService mazmorras) {
        this.mazmorras = mazmorras;
    }

    @Operation(
            summary = "Crear una mazmorra.",
            description = "Usa el nombre de la mazmorra en el CrearMazmorraDTO del cuerpo para crear una mazmorra."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Mazmorra creada con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MazmorraDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "CrearMazmorraDTO inválido.",
                    content = @Content
            )
    })
    @PostMapping
    public ResponseEntity<MazmorraDTO> crear(
            Authentication auth,
            @Parameter(description = "Datos de la mazmorra a crear, siguiendo el tipo CrearMazmorraDTO.", required = true)
            @RequestBody(required = false) CrearMazmorraDTO body) {
        MazmorraDTO creada = mazmorras.crear(auth.getName(), body);
        return ResponseEntity.created(URI.create("/mazmorras/" + creada.id())).body(creada);
    }

    @Operation(
            summary = "Devuelve datos de una mazmorra.",
            description = "Usa el identificador de la mazmorra en el path de la URL para devolver datos de esa mazmorra."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Datos de la mazmorra devueltos con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MazmorraDetalleDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Mazmorra no encontrada.",
                    content = @Content
            )
    })
    @GetMapping("/{id}")
    public MazmorraDetalleDTO detalle(
            @Parameter(description = "ID de la mazmorra.", example = "4", required = true)
            @PathVariable Long id) {
        return mazmorras.detalle(id);
    }

    @Operation(
            summary = "Guarda el mapa de una mazmorra.",
            description = "Usa el identificador de la mazmorra en el path de la URL y las celdas del GuardarMapaDTO del cuerpo paraguardar los datos de los elementos de la mazmorra."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Mapa guardado con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MazmorraDetalleDTO.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Se intentó editar una mazmorra de otra persona.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "GuardarMapaDTO inválido.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Mazmorra no encontrada.",
                    content = @Content
            )
    })
    @PutMapping("/{id}/mapa")
    public MazmorraDetalleDTO guardarMapa(
            @Parameter(description = "ID de la mazmorra.", example = "4", required = true)
            @PathVariable Long id, Authentication auth,
            @Parameter(description = "Datos de los elementos de la mazmorra, siguiendo el tipo GuardarMapaDTO.", required = true)
            @RequestBody(required = false) GuardarMapaDTO body) {
        return mazmorras.guardarMapa(id, auth.getName(), body);
    }

    @Operation(
            summary = "Pone un voto en una mazmorra.",
            description = "Usa el identificador de la mazmorra en el path de la URL y el entero del valor del voto del VotarDTO del cuerpo para poner un voto."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Voto puesto con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MazmorraDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "VotarDTO inválido.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Mazmorra no encontrada.",
                    content = @Content
            )
    })
    @PostMapping("/{id}/votos")
    public MazmorraDTO votar(
            @Parameter(description = "ID de la mazmorra.", example = "4", required = true)
            @PathVariable Long id, Authentication auth,
            @Parameter(description = "Valor del voto, siguiendo el tipo VotarDTO.", required = true)
            @RequestBody(required = false) VotarDTO body) {
        return mazmorras.votar(id, auth.getName(), body);
    }

    @Operation(
            summary = "Devuelve datos de las mazmorras.",
            description = "Devuelve una lista con todas las mazmorras. Si se indica el parámetro creador, "
                    + "solo devuelve las mazmorras creadas por ese usuario."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Datos de las mazmorras devueltos con éxito.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = List.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "El UUID del creador no es válido.",
                    content = @Content
            )
    })
    @GetMapping
    public List<MazmorraDTO> todasMazmorras(
            @Parameter(description = "UUID del creador para filtrar sus mazmorras.", example = "17404e5a-fdce-411a-8362-83bcb6ef3a67")
            @RequestParam(required = false) UUID creador) {
        return mazmorras.todasMazmorras(creador);
    }

    @Operation(
            summary = "Elimina una mazmorra.",
            description = "Usa el identificador de la mazmorra en el path de la URL para borrarla junto con su mapa y sus votos. "
                    + "Solo el creador puede eliminar la mazmorra."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Mazmorra eliminada con éxito.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Se intentó eliminar una mazmorra de otra persona.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Mazmorra no encontrada.",
                    content = @Content
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la mazmorra.", example = "4", required = true)
            @PathVariable Long id, Authentication auth) {
        mazmorras.eliminar(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
