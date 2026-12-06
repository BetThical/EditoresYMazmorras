// Pantalla de juego: roguelike POR TURNOS.
// Cada tecla = una acción = un turno (PATCH); el servidor resuelve además el turno
// de los enemigos, así que el cliente nunca mueve nada por su cuenta: solo pinta
// el estado que devuelve la API.

import { api } from "./api.js";
import { sellarSprite } from "./sprites.js";
import { esEnemigo, nombre } from "./tipos.js";
import { formatearObjeto } from "./objetos.js";

const TAM_CELDA = 32;
const ANCHO = 15;
const ALTO = 15;

const canvas = document.getElementById("lienzoJuego");
const ctx = canvas.getContext("2d");
canvas.width = ANCHO * TAM_CELDA;
canvas.height = ALTO * TAM_CELDA;

const estado = {
    juego: null,
    turnoEnCurso: false,
    terminado: false,
};

// ---------- Estado derivado ----------

function usuarioId() {
    return localStorage.getItem("usuarioId");
}

function miJugadorEn(juego) {
    return juego?.jugadores.find((j) => j.usuario === usuarioId()) ?? null;
}

function yo() {
    return miJugadorEn(estado.juego);
}

function plantaActual() {
    return yo()?.planta ?? 0;
}

function celdaEn(juego, x, y, planta) {
    return juego?.celdasjuego.find((c) => c.planta === planta && c.x === x && c.y === y) ?? null;
}

function contarEnemigos(juego) {
    const jugador = miJugadorEn(juego);
    if (!jugador) return 0;
    return juego.celdasjuego.filter((c) => c.planta === jugador.planta && esEnemigo(c.tipo)).length;
}

function estadoDe(juego) {
    return juego?.estado ?? "JUGANDO";
}

// ---------- Render ----------

function dibujar() {
    ctx.fillStyle = "#1a1c22";
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    const planta = plantaActual();
    const jugador = yo();

    for (const c of estado.juego?.celdasjuego ?? []) {
        if (c.planta === planta) sellarSprite(ctx, c.tipo, c.x, c.y, TAM_CELDA);
    }

    // rejilla tenue por encima del suelo
    ctx.strokeStyle = "rgba(255,255,255,0.06)";
    for (let x = 0; x <= ANCHO; x++) {
        ctx.beginPath();
        ctx.moveTo(x * TAM_CELDA, 0);
        ctx.lineTo(x * TAM_CELDA, canvas.height);
        ctx.stroke();
    }
    for (let y = 0; y <= ALTO; y++) {
        ctx.beginPath();
        ctx.moveTo(0, y * TAM_CELDA);
        ctx.lineTo(canvas.width, y * TAM_CELDA);
        ctx.stroke();
    }

    if (jugador) {
        // sombra bajo el jugador
        ctx.fillStyle = "rgba(0,0,0,0.35)";
        ctx.beginPath();
        ctx.ellipse(jugador.posx * TAM_CELDA + TAM_CELDA / 2,
            jugador.posy * TAM_CELDA + TAM_CELDA - 3, 10, 3, 0, 0, Math.PI * 2);
        ctx.fill();
        sellarSprite(ctx, "JUGADOR", jugador.posx, jugador.posy, TAM_CELDA);
    }

    ctx.fillStyle = "rgba(255,255,255,0.85)";
    ctx.font = "14px monospace";
    ctx.fillText(`Planta ${planta + 1}`, 8, 18);
}

function pintarHud() {
    const jugador = yo();
    document.getElementById("vida").textContent = jugador ? `${jugador.salud}/${jugador.saludmax}` : "-";
    document.getElementById("ataque").textContent = jugador ? jugador.ataque : "-";
    document.getElementById("defensa").textContent = jugador ? jugador.defensa : "-";
    document.getElementById("planta").textContent = jugador ? jugador.planta + 1 : "-";
    document.getElementById("enemigos").textContent = estado.juego ? contarEnemigos(estado.juego) : "-";
    document.getElementById("idPartida").textContent = estado.juego ? estado.juego.id : "-";
}

function mensaje(texto, error = false) {
    const el = document.getElementById("mensaje");
    el.textContent = texto;
    el.classList.toggle("error", error);
}

// ---------- Turnos ----------

// Aplica el estado que devuelve el servidor y resume lo ocurrido en el turno.
// `contexto` describe la casilla a la que se intentaba ir (cofre, escalera...).
function aplicarTurno(nuevo, accion, contexto = {}) {
    const antes = estado.juego;
    const yoAntes = yo();
    estado.juego = nuevo;
    const yoDespues = yo();
    const estadoNuevo = estadoDe(nuevo);
    estado.terminado = estadoNuevo !== "JUGANDO";

    const eventos = [];
    if (contexto.cofre) {
        eventos.push(contexto.cofre.length
            ? `Abres un cofre: ${contexto.cofre.map(formatearObjeto).join(", ")}.`
            : "Abres un cofre vacío.");
    }
    if (contexto.escalera && yoAntes && yoDespues) {
        eventos.push(yoDespues.planta > yoAntes.planta
            ? `Bajas a la planta ${yoDespues.planta + 1}.`
            : "No hay más plantas.");
    }
    if (yoAntes && yoDespues) {
        const dano = (yoAntes.salud ?? 0) - (yoDespues.salud ?? 0);
        if (dano > 0) eventos.push(`Has recibido ${dano} de daño.`);
        if (!estado.terminado && accion.startsWith("MOV")
                && yoAntes.posx === yoDespues.posx && yoAntes.posy === yoDespues.posy) {
            eventos.push("Algo bloquea el paso.");
        }
    }
    if (contarEnemigos(antes) > contarEnemigos(nuevo)) {
        eventos.push("¡Enemigo derrotado!");
    }
    if (estadoNuevo === "VICTORIA") {
        eventos.push("¡Victoria! Has superado la mazmorra.");
    } else if (estadoNuevo === "DERROTA") {
        eventos.push("Has caído. La partida ha terminado.");
    }

    mensaje(eventos.join(" "));
    dibujar();
    pintarHud();
}

async function enviar(accion, contexto = {}) {
    const jugador = yo();
    if (!estado.juego || !jugador || estado.turnoEnCurso || estado.terminado) return;

    estado.turnoEnCurso = true;
    document.getElementById("turno").classList.remove("oculto");
    try {
        const nuevo = await api.accionJugador(estado.juego.id, jugador.usuario, accion);
        aplicarTurno(nuevo, accion, contexto);
    } catch (e) {
        mensaje(e.message, true);
    } finally {
        estado.turnoEnCurso = false;
        document.getElementById("turno").classList.add("oculto");
    }
}

// ---------- Teclado ----------

const DIRECCIONES = {
    ArrowUp: { dx: 0, dy: -1, mov: "MOVU", at: "ATU" },
    ArrowDown: { dx: 0, dy: 1, mov: "MOVD", at: "ATD" },
    ArrowLeft: { dx: -1, dy: 0, mov: "MOVL", at: "ATL" },
    ArrowRight: { dx: 1, dy: 0, mov: "MOVR", at: "ATR" },
    KeyW: { dx: 0, dy: -1, mov: "MOVU", at: "ATU" },
    KeyS: { dx: 0, dy: 1, mov: "MOVD", at: "ATD" },
    KeyA: { dx: -1, dy: 0, mov: "MOVL", at: "ATL" },
    KeyD: { dx: 1, dy: 0, mov: "MOVR", at: "ATR" },
};

document.addEventListener("keydown", (ev) => {
    if (!estado.juego || estado.terminado) return;
    if (ev.repeat) return; // una pulsación = un turno, sin autorepeat

    if (ev.code === "Space") {
        ev.preventDefault();
        enviar("NADA"); // esperar también consume turno
        return;
    }

    const dir = DIRECCIONES[ev.code];
    if (!dir) return;
    ev.preventDefault();

    const jugador = yo();
    if (!jugador) return;
    const objetivo = celdaEn(estado.juego, jugador.posx + dir.dx, jugador.posy + dir.dy, jugador.planta);
    const contexto = {
        cofre: objetivo?.tipo === "COFRE" ? [...(objetivo.objetos ?? [])] : null,
        escalera: objetivo?.tipo === "ESCALERA",
    };
    // Caminar contra un enemigo = atacar, con la misma tecla.
    enviar(objetivo && esEnemigo(objetivo.tipo) ? dir.at : dir.mov, contexto);
});

// ---------- Ratón: información de la casilla ----------

function celdaDeEvento(ev) {
    const rect = canvas.getBoundingClientRect();
    const x = Math.floor((ev.clientX - rect.left) / (rect.width / ANCHO));
    const y = Math.floor((ev.clientY - rect.top) / (rect.height / ALTO));
    if (x < 0 || y < 0 || x >= ANCHO || y >= ALTO) return null;
    return { x, y };
}

canvas.addEventListener("mousemove", (ev) => {
    const info = document.getElementById("infoCelda");
    if (!estado.juego) {
        info.textContent = "";
        return;
    }
    const pos = celdaDeEvento(ev);
    const celda = pos ? celdaEn(estado.juego, pos.x, pos.y, plantaActual()) : null;
    if (!celda) {
        info.textContent = "Vacío";
    } else if (celda.tipo === "COFRE") {
        info.textContent = celda.objetos?.length
            ? `Cofre: ${celda.objetos.map(formatearObjeto).join(", ")}`
            : "Cofre vacío";
    } else if (esEnemigo(celda.tipo)) {
        info.textContent = `${nombre(celda.tipo)} · ${celda.salud} PV`;
    } else {
        info.textContent = nombre(celda.tipo);
    }
});

canvas.addEventListener("mouseleave", () => {
    document.getElementById("infoCelda").textContent = "";
});

// ---------- Arranque / abandono ----------

function mostrarPartida(juego) {
    estado.juego = juego;
    const fin = estadoDe(juego);
    estado.terminado = fin !== "JUGANDO";
    document.getElementById("inicio").classList.add("oculto");
    document.getElementById("partida").classList.remove("oculto");
    history.replaceState(null, "", `?juego=${juego.id}&mazmorra=${juego.mazmorra}`);
    mensaje(fin === "VICTORIA"
        ? "¡Victoria! Has superado la mazmorra."
        : fin === "DERROTA" ? "Has caído. La partida ha terminado." : "");
    dibujar();
    pintarHud();
}

document.getElementById("formJuego").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    const errorInicio = document.getElementById("errorInicio");
    errorInicio.textContent = "";

    const mazmorra = Number(document.getElementById("idMazmorra").value);
    if (!Number.isInteger(mazmorra) || mazmorra <= 0) {
        errorInicio.textContent = "Id de mazmorra no válido.";
        return;
    }
    const usuario = usuarioId();
    if (!usuario) {
        location.href = "/";
        return;
    }
    try {
        mostrarPartida(await api.crearJuego(mazmorra));
    } catch (e) {
        errorInicio.textContent = e.message;
    }
});

document.getElementById("salir").addEventListener("click", () => {
    estado.juego = null;
    estado.terminado = false;
    document.getElementById("partida").classList.add("oculto");
    document.getElementById("inicio").classList.remove("oculto");
    document.getElementById("infoCelda").textContent = "";
    history.replaceState(null, "", location.pathname);
    mensaje("");
});

// Si no hay sesión JWT, no se puede jugar: volver al login.
async function arrancar() {
    if (!api.estaIdentificado()) {
        location.replace("/");
        return;
    }
    // Puede haber token sin usuarioId si la sesión se restauró en otra página.
    if (!usuarioId()) {
        try {
            const usuario = await api.me();
            localStorage.setItem("usuarioId", usuario.id);
        } catch {
            location.replace("/");
            return;
        }
    }

    const params = new URLSearchParams(location.search);
    if (params.get("mazmorra")) {
        document.getElementById("idMazmorra").value = params.get("mazmorra");
    }
    // Recuperar una partida en curso (?juego=id).
    if (params.get("juego")) {
        api.getJuego(params.get("juego"))
            .then(mostrarPartida)
            .catch((e) => mensaje(e.message, true));
    }
}

arrancar();
