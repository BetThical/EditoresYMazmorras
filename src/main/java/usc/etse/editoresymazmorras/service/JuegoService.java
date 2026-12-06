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

    // Distancia (Manhattan) a la que un enemigo detecta al jugador y empieza a perseguirlo.
    private static final int RADIO_AGRO = 8;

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
    // y coloca al jugador en la casilla ENTRADA (o en 0,0 si no hay ninguna).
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
        int spawnX = 0;
        int spawnY = 0;
        int spawnPlanta = 0;
        for (CeldaDTO celda : detalle.celdas()) {
            if (celda.tipo() == TipoElemento.ENTRADA) {
                // El jugador empieza en la entrada (si hay varias, la primera).
                spawnX = celda.x();
                spawnY = celda.y();
                spawnPlanta = celda.planta();
            }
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
        jugador.setPosx(spawnX);
        jugador.setPosy(spawnY);
        jugador.setPlanta(spawnPlanta);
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

    // PATCH /juegos/{idjuego}/jugadores/{idjugador}: aplica una acción del jugador.
    // Un PATCH = un turno: después de la acción del jugador actúan los enemigos.
    @Transactional
    public JuegoDetalleDTO modificarJugador(JsonNode codigo, Long idjuego, UUID idjugador) {
        buscarJuego(idjuego);
        Jugador jugador = jugadores.findById(new JugadorId(idjugador, idjuego))
                .orElseThrow(() -> new NoEncontradoException("Jugador no encontrado"));

        // Un jugador muerto ya no puede actuar.
        if (jugador.getSalud() == null || jugador.getSalud() <= 0) {
            return detalleJuego(idjuego);
        }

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
            case NADA -> { /* esperar también consume turno */ }
        }

        turnoEnemigos(jugador);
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
            // Al morir deja suelo libre (el mapa siempre guarda un tipo por casilla).
            enemigo.setTipo(TipoElemento.SUELO);
            enemigo.setSalud(1_000_000);
        } else {
            enemigo.setSalud(salud);
        }
        elementosjuegos.save(enemigo);
    }

    // ---------- Turno de los enemigos ----------

    // Un turno del jugador va seguido del turno de todos los enemigos de su planta:
    // si están al lado atacan; si están dentro del radio de agro, dan un paso hacia él.
    private void turnoEnemigos(Jugador jugador) {
        List<ElementoJuego> enemigos = elementosjuegos.findByJuego(jugador.getId().getJuego()).stream()
                .filter(e -> e.getPlanta().equals(jugador.getPlanta()) && esEnemigo(e.getTipo()))
                .toList();
        for (ElementoJuego enemigo : enemigos) {
            if (jugador.getSalud() <= 0) {
                break;
            }
            int dx = jugador.getPosx() - enemigo.getPosx();
            int dy = jugador.getPosy() - enemigo.getPosy();
            int distancia = Math.abs(dx) + Math.abs(dy);
            if (distancia == 1) {
                jugador.setSalud(Math.max(0, jugador.getSalud() - danoEnemigo(enemigo.getTipo())));
            } else if (distancia <= RADIO_AGRO) {
                moverEnemigo(enemigo, jugador, dx, dy);
            }
        }
    }

    // Se acerca un paso, priorizando el eje en el que hay más distancia.
    private void moverEnemigo(ElementoJuego enemigo, Jugador jugador, int dx, int dy) {
        int px = Integer.signum(dx);
        int py = Integer.signum(dy);
        if (Math.abs(dx) >= Math.abs(dy)) {
            if (!moverA(enemigo, jugador, px, 0)) {
                moverA(enemigo, jugador, 0, py);
            }
        } else {
            if (!moverA(enemigo, jugador, 0, py)) {
                moverA(enemigo, jugador, px, 0);
            }
        }
    }

    private boolean moverA(ElementoJuego enemigo, Jugador jugador, int dx, int dy) {
        if (dx == 0 && dy == 0) {
            return false;
        }
        int nx = enemigo.getPosx() + dx;
        int ny = enemigo.getPosy() + dy;
        if (nx < 0 || ny < 0 || nx >= TAM_MAPA || ny >= TAM_MAPA) {
            return false;
        }
        // El jugador no es un elemento del mapa: nunca se pisa su casilla.
        if (nx == jugador.getPosx() && ny == jugador.getPosy()) {
            return false;
        }
        var destino = elementosjuegos.findByJuegoAndPosxAndPosyAndPlanta(
                enemigo.getJuego(), nx, ny, enemigo.getPlanta());
        // Solo se pisa suelo libre: el mapa guarda un único tipo por casilla.
        if (destino.isEmpty() || destino.get().getTipo() != TipoElemento.SUELO) {
            return false;
        }
        // Mover la entidad cambiaría (x,y) y chocaría con la UNIQUE de posición:
        // se intercambian los tipos de casilla (enemigo <-> suelo).
        ElementoJuego suelo = destino.get();
        TipoElemento tipoEnemigo = enemigo.getTipo();
        Integer saludEnemigo = enemigo.getSalud();
        suelo.setTipo(tipoEnemigo);
        suelo.setSalud(saludEnemigo);
        enemigo.setTipo(TipoElemento.SUELO);
        enemigo.setSalud(1_000_000);
        elementosjuegos.save(suelo);
        elementosjuegos.save(enemigo);
        return true;
    }

    // Daño por golpe según la familia y el nivel del enemigo.
    private static int danoEnemigo(TipoElemento tipo) {
        return switch (tipo) {
            case ZOMBI, GELATINA, BRUJO -> 1;
            case ZOMBIBRONCE, GELATINABRONCE, BRUJOBRONCE -> 2;
            case ZOMBIPLATA, GELATINAPLATA, BRUJOPLATA -> 3;
            case ZOMBIORO, GELATINAORO, BRUJOORO -> 4;
            default -> 0;
        };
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
