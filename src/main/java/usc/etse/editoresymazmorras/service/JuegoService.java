package usc.etse.editoresymazmorras.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import usc.etse.editoresymazmorras.dto.*;
import usc.etse.editoresymazmorras.exception.NoEncontradoException;
import usc.etse.editoresymazmorras.exception.PeticionInvalidaException;
import usc.etse.editoresymazmorras.exception.ProhibidoException;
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
    public JuegoDetalleDTO anadirJuego(JuegoInicioDTO body, String username) {
        if (body == null || body.mazmorra() == null) {
            throw new PeticionInvalidaException("mazmorra obligatoria");
        }
        UUID usuario = usuarios.exigirUsuario(username);
        MazmorraDetalleDTO detalle = mazmorraService.detalle(body.mazmorra());

        Juego j = new Juego();
        j.setMazmorra(body.mazmorra());
        j = juegos.save(j);

        List<CeldaJuegoDTO> dtoceldas = new ArrayList<>();
        int spawnX = 0;
        int spawnY = 0;
        int spawnPlanta = 0;
        boolean spawnEncontrada = false;
        for (CeldaDTO celda : detalle.celdas()) {
            if (celda.tipo() == TipoElemento.ENTRADA
                    && (!spawnEncontrada || celda.planta() < spawnPlanta)) {
                // Empieza en la entrada de la planta más baja (la primera que aparezca).
                spawnX = celda.x();
                spawnY = celda.y();
                spawnPlanta = celda.planta();
                spawnEncontrada = true;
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

        //Se crea y se guarda el jugador.
        Jugador jugador = new Jugador();
        jugador.setId(new JugadorId(usuario, j.getId()));
        jugador.setSalud(20);
        jugador.setSaludmax(20);
        jugador.setAtaque(1);
        jugador.setDefensa(0);
        jugador.setPosx(spawnX);
        jugador.setPosy(spawnY);
        jugador.setPlanta(spawnPlanta);
        jugador.setUltimaaccionintentada(TipoAccion.NADA);
        jugador = jugadores.save(jugador);

        return new JuegoDetalleDTO(j.getId(), j.getMazmorra(), estadoDe(j, jugador),
                List.of(JugadorDTO.de(jugador)), dtoceldas);
    }

    // GET /juegos/{id}: estado completo de la partida.
    @Transactional(readOnly = true)
    public JuegoDetalleDTO detalleJuego(Long idjuego) {
        Juego j = buscarJuego(idjuego);
        List<CeldaJuegoDTO> dtoceldas = new ArrayList<>();
        //Itera sobre las celdas para obtener sus datos.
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
        List<Jugador> lista = jugadores.buscarPorJuego(j.getId());
        List<JugadorDTO> dtojugadores = lista.stream()
                .map(JugadorDTO::de)
                .toList();
        EstadoJuego estado = lista.isEmpty() ? EstadoJuego.JUGANDO : estadoDe(j, lista.get(0));
        return new JuegoDetalleDTO(j.getId(), j.getMazmorra(), estado, dtojugadores, dtoceldas);
    }

    // PATCH /juegos/{idjuego}/jugadores/{idjugador}: aplica una acción del jugador.
    // Un PATCH = un turno: después de la acción del jugador actúan los enemigos.
    @Transactional
    public JuegoDetalleDTO modificarJugador(JsonNode codigo, Long idjuego, UUID idjugador) {
        buscarJuego(idjuego);
        Jugador jugador = jugadores.findById(new JugadorId(idjugador, idjuego))
                .orElseThrow(() -> new NoEncontradoException("Jugador no encontrado"));

        // Partida terminada (muerte o victoria): no se admiten más turnos.
        JuegoDetalleDTO actual = detalleJuego(idjuego);
        if (actual.estado() != EstadoJuego.JUGANDO) {
            return actual;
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
        // Fuera del mapa pintado no hay casilla: no se puede caminar.
        if (destino.isEmpty()) {
            return;
        }
        TipoElemento tipo = destino.get().getTipo();
        // No se atraviesan muros ni enemigos (para eso está atacar).
        if (tipo == TipoElemento.MURO || esEnemigo(tipo)) {
            return;
        }
        jugador.setPosx(nx);
        jugador.setPosy(ny);

        // Pisar ciertas casillas tiene efecto inmediato.
        if (tipo == TipoElemento.COFRE) {
            abrirCofre(jugador, destino.get());
        } else if (tipo == TipoElemento.ESCALERA) {
            bajarPlanta(jugador);
        }
    }

    // Abre el cofre de la casilla, aplica sus objetos y deja la casilla como suelo.
    private void abrirCofre(Jugador jugador, ElementoJuego casilla) {
        cofresjuegos.findById(new ElementoJuegoId(casilla.getId(), casilla.getJuego()))
                .ifPresent(cofre -> {
                    for (String objeto : cofre.getObjetos()) {
                        aplicarObjeto(jugador, objeto);
                    }
                    cofresjuegos.delete(cofre);
                });
        casilla.setTipo(TipoElemento.SUELO);
        casilla.setSalud(1_000_000);
        elementosjuegos.save(casilla);
    }

    // Catálogo de efectos del botín. Debe coincidir con objetos.js del frontend.
    private static void aplicarObjeto(Jugador jugador, String objeto) {
        if (objeto == null) {
            return;
        }
        switch (objeto) {
            case "pocion_vida" -> jugador.setSalud(
                    Math.min(nvl(jugador.getSaludmax()), nvl(jugador.getSalud()) + 20));
            case "anillo" -> {
                // Sube la vida máxima y cura lo mismo.
                jugador.setSaludmax(nvl(jugador.getSaludmax()) + 5);
                jugador.setSalud(nvl(jugador.getSalud()) + 5);
            }
            case "pocion_fuerza" -> jugador.setAtaque(nvl(jugador.getAtaque()) + 2);
            case "espada_corta" -> jugador.setAtaque(nvl(jugador.getAtaque()) + 3);
            case "hacha_madera" -> jugador.setAtaque(nvl(jugador.getAtaque()) + 4);
            case "escudo_madera" -> jugador.setDefensa(nvl(jugador.getDefensa()) + 2);
            case "escudo_hierro" -> jugador.setDefensa(nvl(jugador.getDefensa()) + 4);
            case "amuleto" -> jugador.setDefensa(nvl(jugador.getDefensa()) + 1);
            default -> { /* objeto desconocido: se ignora */ }
        }
    }

    // Baja una planta, apareciendo en su ENTRADA (o en la misma posición / primer suelo).
    private void bajarPlanta(Jugador jugador) {
        List<ElementoJuego> celdas = elementosjuegos.findByJuego(jugador.getId().getJuego());
        int planta = jugador.getPlanta();
        int siguiente = celdas.stream()
                .mapToInt(ElementoJuego::getPlanta)
                .filter(p -> p > planta)
                .min()
                .orElse(-1);
        if (siguiente < 0) {
            return; // no hay más plantas
        }

        var entrada = celdas.stream()
                .filter(e -> e.getPlanta() == siguiente && e.getTipo() == TipoElemento.ENTRADA)
                .findFirst();
        if (entrada.isPresent()) {
            jugador.setPosx(entrada.get().getPosx());
            jugador.setPosy(entrada.get().getPosy());
        } else {
            boolean mismaPosicion = celdas.stream().anyMatch(e -> e.getPlanta() == siguiente
                    && e.getPosx().equals(jugador.getPosx()) && e.getPosy().equals(jugador.getPosy())
                    && e.getTipo() != TipoElemento.MURO);
            if (!mismaPosicion) {
                var libre = celdas.stream()
                        .filter(e -> e.getPlanta() == siguiente && e.getTipo() == TipoElemento.SUELO)
                        .findFirst();
                if (libre.isEmpty()) {
                    return;
                }
                jugador.setPosx(libre.get().getPosx());
                jugador.setPosy(libre.get().getPosy());
            }
        }
        jugador.setPlanta(siguiente);
    }

    private static int nvl(Integer valor) {
        return valor == null ? 0 : valor;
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
            if (puedeAtacar(jugador,enemigo,distancia)) {
                int dano = Math.max(1, danoEnemigo(enemigo.getTipo()) - nvl(jugador.getDefensa()));
                jugador.setSalud(Math.max(0, jugador.getSalud() - dano));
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
            case GELATINA, BRUJO -> 1;
            case GELATINABRONCE, ZOMBI, BRUJOBRONCE -> 2;
            case GELATINAPLATA, ZOMBIBRONCE, BRUJOPLATA -> 4;
            case GELATINAORO, ZOMBIPLATA, BRUJOORO -> 8;
            case ZOMBIORO -> 16;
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

    // ---------- Condición de victoria/derrota ----------

    private EstadoJuego estadoDe(Juego juego, Jugador jugador) {
        if (jugador == null) {
            return EstadoJuego.JUGANDO;
        }
        if (jugador.getSalud() == null || jugador.getSalud() <= 0) {
            return EstadoJuego.DERROTA;
        }
        // Se gana al pisar la SALIDA o al limpiar todos los enemigos de la mazmorra.
        if (enSalida(juego, jugador) || sinEnemigos(juego.getId())) {
            return EstadoJuego.VICTORIA;
        }
        return EstadoJuego.JUGANDO;
    }

    //Comprueba si el jugador se encuentra en una salida.
    private boolean enSalida(Juego juego, Jugador jugador) {
        return elementosjuegos.findByJuegoAndPosxAndPosyAndPlanta(
                juego.getId(), jugador.getPosx(), jugador.getPosy(), jugador.getPlanta())
                .map(e -> e.getTipo() == TipoElemento.SALIDA)
                .orElse(false);
    }

    //Comprueba si no hay enemigos.
    private boolean sinEnemigos(Long idjuego) {
        return elementosjuegos.findByJuego(idjuego).stream()
                .noneMatch(e -> esEnemigo(e.getTipo()));
    }

    //Comprueba si un elemento es un enemigo.
    private static boolean esEnemigo(TipoElemento tipo) {
        return switch (tipo) {
            case ZOMBI, GELATINA, BRUJO,
                    ZOMBIBRONCE, GELATINABRONCE, BRUJOBRONCE,
                    ZOMBIPLATA, GELATINAPLATA, BRUJOPLATA,
                    ZOMBIORO, GELATINAORO, BRUJOORO -> true;
            default -> false;
        };
    }

    //Devuelve la salud inicial de un elemento.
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

    //Comprueba si un enemigo puede atacar al jugador.
    private Boolean puedeAtacar(Jugador j, ElementoJuego e, int distancia){
        if(distancia==1){
            return Boolean.TRUE;
        }
        else if(e.getTipo().equals(TipoElemento.BRUJO)||e.getTipo().equals(TipoElemento.BRUJOBRONCE)||e.getTipo().equals(TipoElemento.BRUJOPLATA)||e.getTipo().equals(TipoElemento.BRUJOORO)){
            if(j.getPosx().equals(e.getPosx())||j.getPosy().equals(e.getPosy())){
                return Boolean.TRUE;
            }
            else{
                return Boolean.FALSE;
            }
        }
        else{
            return Boolean.FALSE;
        }
    }

    //Devuelve una lista con juegos disponibles para el usuario.
    public List<JuegoDTO> listaJuegos(UUID usuario) {
        List<Juego> listabase=juegos.findAll();
        List<JuegoDTO> listadto=new ArrayList<>();
        for(Juego j:listabase){
            List<Jugador> ju=jugadores.buscarPorJuego(j.getId());
            for(Jugador jugador:ju){
                if(jugador.getId().getUsuario().equals(usuario)){
                    listadto.add(JuegoDTO.de(j));
                    break;
                }
            }
        }
        return listadto;
    }

    //Elimina el juego especificado, si pertenece al usuario.
    public void eliminarJuego(Long idjuego, UUID usuario) {
        List<Jugador> j=jugadores.buscarPorJuego(idjuego);
        Boolean encontrado=Boolean.FALSE;
        for(Jugador jugador:j){
            if(jugador.getId().getUsuario().equals(usuario)){
                encontrado=Boolean.TRUE;
            }
        }
        if(encontrado){
            juegos.deleteById(idjuego);
            return;
        }
        else{
            throw new ProhibidoException("No puede eliminar un juego de otro usuario.");
        }
    }
}
