package usc.etse.editoresymazmorras.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import usc.etse.editoresymazmorras.dto.*;
import usc.etse.editoresymazmorras.exception.NoEncontradoException;
import usc.etse.editoresymazmorras.exception.PeticionInvalidaException;
import usc.etse.editoresymazmorras.model.*;
import usc.etse.editoresymazmorras.repository.*;

// Reglas de negocio de una partida: crear el juego a partir de una mazmorra,
// consultar su estado y aplicar la acción que pide el jugador.
@Service
public class JuegoService {

    // Tamaño de la rejilla del editor (ANCHO/ALTO en editor.js).
    private static final int TAM_MAPA = 15;

    private final JuegoRepository juegos;
    private final ElementoJuegoRepository elementosjuegos;
    private final CofreJuegoRepository cofresjuegos;
    private final JugadorRepository jugadores;
    private final MazmorraService mazmorraService;
    private final UsuarioService usuarios;

    public JuegoService(JuegoRepository juegos, ElementoJuegoRepository elementosjuegos,
            CofreJuegoRepository cofresjuegos, JugadorRepository jugadores,
            MazmorraService mazmorraService, UsuarioService usuarios) {
        this.juegos = juegos;
        this.elementosjuegos = elementosjuegos;
        this.cofresjuegos = cofresjuegos;
        this.jugadores = jugadores;
        this.mazmorraService = mazmorraService;
        this.usuarios = usuarios;
    }

    // POST /juegos: clona el mapa de la mazmorra como estado inicial de la partida
    // y coloca al jugador en (0,0,0).
    @Transactional
    public JuegoDetalleDTO anadirJuego(JuegoInicioDTO body) {
        if (body == null || body.mazmorra() == null) {
            throw new PeticionInvalidaException("mazmorra obligatoria");
        }
        UUID usuario = usuarios.exigirUsuario(body.usuario());
        MazmorraDetalleDTO detalle = mazmorraService.detalle(body.mazmorra());

        Juego j = new Juego();
        j.setMazmorra(body.mazmorra());
        j = juegos.save(j);

        List<CeldaJuegoDTO> dtoceldas = new ArrayList<>();
        for (CeldaDTO celda : detalle.celdas()) {
            ElementoJuego e = new ElementoJuego();
            e.setId(elementosjuegos.siguienteId());
            e.setJuego(j.getId());
            e.setTipo(celda.tipo());
            e.setPosx(celda.x());
            e.setPosy(celda.y());
            e.setPlanta(celda.planta());
            e.setSalud(saludInicial(celda.tipo()));
            e = elementosjuegos.save(e);

            List<String> objetos = List.of();
            if (celda.tipo() == TipoElemento.COFRE) {
                Cofre cofre = mazmorraService.cofreElemento(
                        new ElementoMazmorraId(j.getMazmorra(), celda.x(), celda.y(), celda.planta()));
                CofreJuego cofrejuego = new CofreJuego();
                cofrejuego.setId(e.getId());
                cofrejuego.setJuego(e.getJuego());
                cofrejuego.setObjetos(cofre.getObjetos().clone());
                cofrejuego = cofresjuegos.save(cofrejuego);
                objetos = List.of(cofrejuego.getObjetos());
            }
            dtoceldas.add(new CeldaJuegoDTO(e.getId(), e.getSalud(), e.getPosx(), e.getPosy(),
                    e.getPlanta(), e.getTipo(), objetos));
        }

        Jugador jugador = new Jugador();
        jugador.setId(new JugadorId(usuario, j.getId()));
        jugador.setSalud(20);
        jugador.setSaludmax(20);
        jugador.setAtaque(1);
        jugador.setPosx(0);
        jugador.setPosy(0);
        jugador.setPlanta(0);
        jugador.setUltimaaccionintentada(TipoAccion.NADA);
        jugador = jugadores.save(jugador);

        return new JuegoDetalleDTO(j.getId(), j.getMazmorra(),
                List.of(JugadorDTO.de(jugador)), dtoceldas);
    }

    // GET /juegos/{id}: estado completo de la partida.
    @Transactional(readOnly = true)
    public JuegoDetalleDTO detalleJuego(Long idjuego) {
        Juego j = buscarJuego(idjuego);
        List<CeldaJuegoDTO> dtoceldas = new ArrayList<>();
        for (ElementoJuego e : elementosjuegos.findByJuego(j.getId())) {
            List<String> objetos = List.of();
            if (e.getTipo() == TipoElemento.COFRE) {
                CofreJuego cofrejuego = cofresjuegos
                        .findById(new ElementoJuegoId(e.getId(), e.getJuego()))
                        .orElseThrow(() -> new NoEncontradoException("Cofre no encontrado"));
                objetos = List.of(cofrejuego.getObjetos());
            }
            dtoceldas.add(new CeldaJuegoDTO(e.getId(), e.getSalud(), e.getPosx(), e.getPosy(),
                    e.getPlanta(), e.getTipo(), objetos));
        }
        List<JugadorDTO> dtojugadores = jugadores.buscarPorJuego(j.getId()).stream()
                .map(JugadorDTO::de)
                .toList();
        return new JuegoDetalleDTO(j.getId(), j.getMazmorra(), dtojugadores, dtoceldas);
    }

    // PATCH /juegos/{idjuego}/jugadores/{idjugador}: aplica una acción y devuelve el estado.
    @Transactional
    public JuegoDetalleDTO modificarJugador(JsonNode codigo, Long idjuego, UUID idjugador) {
        buscarJuego(idjuego);
        Jugador jugador = jugadores.findById(new JugadorId(idjugador, idjuego))
                .orElseThrow(() -> new NoEncontradoException("Jugador no encontrado"));

        TipoAccion accion = leerAccion(codigo);
        jugador.setUltimaaccionintentada(accion);
        switch (accion) {
            case MOVU -> mover(jugador, 0, -1);
            case MOVD -> mover(jugador, 0, 1);
            case MOVL -> mover(jugador, -1, 0);
            case MOVR -> mover(jugador, 1, 0);
            case ATU -> atacar(jugador, 0, -1);
            case ATD -> atacar(jugador, 0, 1);
            case ATL -> atacar(jugador, -1, 0);
            case ATR -> atacar(jugador, 1, 0);
            case NADA -> { /* sin efecto */ }
        }
        jugadores.save(jugador);
        return detalleJuego(idjuego);
    }

    // ---------- Acciones ----------

    private void mover(Jugador jugador, int dx, int dy) {
        int nx = jugador.getPosx() + dx;
        int ny = jugador.getPosy() + dy;
        if (nx < 0 || ny < 0 || nx >= TAM_MAPA || ny >= TAM_MAPA) {
            return;
        }
        var destino = elementosjuegos.findByJuegoAndPosxAndPosyAndPlanta(
                jugador.getId().getJuego(), nx, ny, jugador.getPlanta());
        // No se atraviesan muros ni enemigos (para eso está atacar).
        if (destino.isPresent() && (destino.get().getTipo() == TipoElemento.MURO
                || esEnemigo(destino.get().getTipo()))) {
            return;
        }
        jugador.setPosx(nx);
        jugador.setPosy(ny);
    }

    private void atacar(Jugador jugador, int dx, int dy) {
        int nx = jugador.getPosx() + dx;
        int ny = jugador.getPosy() + dy;
        var objetivo = elementosjuegos.findByJuegoAndPosxAndPosyAndPlanta(
                jugador.getId().getJuego(), nx, ny, jugador.getPlanta());
        if (objetivo.isEmpty() || !esEnemigo(objetivo.get().getTipo())) {
            return;
        }
        ElementoJuego enemigo = objetivo.get();
        int ataque = jugador.getAtaque() == null ? 1 : jugador.getAtaque();
        int salud = (enemigo.getSalud() == null ? 0 : enemigo.getSalud()) - ataque;
        if (salud <= 0) {
            elementosjuegos.delete(enemigo);
        } else {
            enemigo.setSalud(salud);
            elementosjuegos.save(enemigo);
        }
    }

    // El cuerpo puede ser el nombre de la acción ("MOVU") o {"accion": "MOVU"}.
    private TipoAccion leerAccion(JsonNode codigo) {
        if (codigo == null || codigo.isNull()) {
            return TipoAccion.NADA;
        }
        String texto = codigo.isString()
                ? codigo.asString()
                : codigo.path("accion").asString(codigo.path("codigo").asString(""));
        if (texto == null || texto.isBlank()) {
            return TipoAccion.NADA;
        }
        try {
            return TipoAccion.valueOf(texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new PeticionInvalidaException("Acción desconocida: " + texto);
        }
    }

    private Juego buscarJuego(Long idjuego) {
        return juegos.findById(idjuego)
                .orElseThrow(() -> new NoEncontradoException("Juego no encontrado"));
    }

    private static boolean esEnemigo(TipoElemento tipo) {
        return switch (tipo) {
            case ZOMBI, GELATINA, BRUJO,
                    ZOMBIBRONCE, GELATINABRONCE, BRUJOBRONCE,
                    ZOMBIPLATA, GELATINAPLATA, BRUJOPLATA,
                    ZOMBIORO, GELATINAORO, BRUJOORO -> true;
            default -> false;
        };
    }

    private static int saludInicial(TipoElemento tipo) {
        return switch (tipo) {
            case ZOMBI -> 5;
            case GELATINA -> 10;
            case BRUJO -> 3;
            case ZOMBIBRONCE -> 10;
            case GELATINABRONCE -> 20;
            case BRUJOBRONCE -> 6;
            case ZOMBIPLATA -> 20;
            case GELATINAPLATA -> 40;
            case BRUJOPLATA -> 12;
            case ZOMBIORO -> 40;
            case GELATINAORO -> 80;
            case BRUJOORO -> 24;
            // Suelo, muros, cofres... no son combatientes.
            default -> 1_000_000;
        };
    }
}
