// Pantalla de juego: roguelike POR TURNOS.
// Cada tecla = una acción = un turno (PATCH); el servidor resuelve además el turno
// de los enemigos, así que el cliente nunca mueve nada por su cuenta: solo pinta
// el estado que devuelve la API.

import { api } from "./api.js";
import { montarPerfil } from "./perfil.js";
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

const finModal = document.getElementById("finPartida");
const finPanel = document.getElementById("finPanel");
const finTitulo = document.getElementById("finTitulo");
const finTexto = document.getElementById("finTexto");
const finDatos = document.getElementById("finDatos");
const barraVida = document.getElementById("barraVida");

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

    if (jugador && jugador.saludmax) {
        const pct = Math.max(0, Math.min(100, (jugador.salud / jugador.saludmax) * 100));
        barraVida.style.width = `${pct}%`;
        barraVida.classList.toggle("media", pct <= 60 && pct > 30);
        barraVida.classList.toggle("baja", pct <= 30);
    } else {
        barraVida.style.width = "0%";
        barraVida.classList.remove("media", "baja");
    }
}

function mensaje(texto, error = false) {
    const el = document.getElementById("mensaje");
    el.textContent = texto;
    el.classList.toggle("error", error);
}

function destelloCanvas(clase) {
    canvas.classList.remove(clase);
    void canvas.offsetWidth; // reinicia la animación
    canvas.classList.add(clase);
}

// ---------- Fin de partida ----------

function datoFin(etiqueta, valor) {
    const span = document.createElement("span");
    span.append(`${etiqueta} `);
    const b = document.createElement("b");
    b.textContent = valor;
    span.append(b);
    return span;
}

function mostrarFin(resultado) {
    if (!estado.juego || !finModal.classList.contains("oculto")) return;

    const victoria = resultado === "VICTORIA";
    const jugador = yo();

    finPanel.classList.toggle("victoria", victoria);
    finPanel.classList.toggle("derrota", !victoria);
    finTitulo.textContent = victoria ? "¡Mazmorra superada!" : "Te han derrotado";
    finTexto.textContent = victoria
        ? "Has salido con vida. ¿Te atreves con otra?"
        : "No pasa nada: vuelve a intentarlo o elige otra mazmorra.";

    finDatos.replaceChildren();
    if (jugador) {
        finDatos.append(datoFin("Planta", String(jugador.planta + 1)));
        finDatos.append(datoFin("Vida", `${Math.max(0, jugador.salud)}/${jugador.saludmax}`));
    }
    finDatos.append(datoFin("Enemigos restantes", String(contarEnemigos(estado.juego))));

    finModal.classList.remove("oculto");
    // Enfocamos el panel, no un botón: si venías pulsando espacio no reinicias sin querer.
    finPanel.focus();
}

function ocultarFin() {
    finModal.classList.add("oculto");
}

// ---------- Selector de mazmorras ----------

const listaMazmorras = document.getElementById("listaMazmorras");
const estadoLista = document.getElementById("estadoLista");
const filtroCreador = document.getElementById("filtroCreador");
const ordenMazmorras = document.getElementById("ordenMazmorras");
const buscarMazmorra = document.getElementById("buscarMazmorra");

let mazmorras = [];
let cargandoLista = false;
const nombresMazmorras = new Map();

function puntuacion(m) {
    return (m.upvotes ?? 0) - (m.downvotes ?? 0);
}

const ORDENES = {
    puntuacion: (a, b) => puntuacion(b) - puntuacion(a) || b.upvotes - a.upvotes || b.id - a.id,
    votos: (a, b) => (b.upvotes + b.downvotes) - (a.upvotes + a.downvotes)
        || puntuacion(b) - puntuacion(a) || b.id - a.id,
    recientes: (a, b) => b.id - a.id,
    nombre: (a, b) => a.nombre.localeCompare(b.nombre, "es"),
};

function esMia(m) {
    return !!usuarioId() && String(m.creador).toLowerCase() === usuarioId().toLowerCase();
}

// Muestra siempre el username del creador (también el tuyo); si no viniera, UUID corto.
function nombreCreador(m) {
    return m.creadorUsername || `${String(m.creador).slice(0, 8)}…`;
}

async function cargarMazmorras() {
    if (cargandoLista) return;
    cargandoLista = true;
    estadoLista.textContent = "Cargando mazmorras…";
    try {
        const creador = filtroCreador.value === "mias" ? usuarioId() : null;
        mazmorras = await api.listarMazmorras(creador);
        for (const m of mazmorras) nombresMazmorras.set(Number(m.id), m.nombre);
        estadoLista.textContent = "";
    } catch (e) {
        mazmorras = [];
        estadoLista.textContent = e.message;
    } finally {
        cargandoLista = false;
        renderLista();
    }
}

function renderLista() {
    const busqueda = buscarMazmorra.value.trim().toLowerCase();
    const orden = ORDENES[ordenMazmorras.value] ?? ORDENES.puntuacion;
    const visibles = mazmorras
        .filter((m) => !busqueda || m.nombre.toLowerCase().includes(busqueda))
        .sort(orden);

    listaMazmorras.replaceChildren();

    if (!visibles.length) {
        const vacio = document.createElement("p");
        vacio.className = "ayuda vacio";
        vacio.textContent = mazmorras.length
            ? "Ninguna mazmorra coincide con la búsqueda."
            : (filtroCreador.value === "mias"
                ? "Todavía no has creado ninguna mazmorra. ¡Hazlo en el editor!"
                : "Todavía no hay mazmorras. ¡Crea la primera en el editor!");
        listaMazmorras.appendChild(vacio);
        return;
    }

    for (const m of visibles) {
        listaMazmorras.appendChild(tarjetaMazmorra(m));
    }
}

function botonVoto(m, valor, simbolo) {
    const boton = document.createElement("button");
    boton.className = "voto";
    boton.dataset.valor = valor;
    boton.title = valor > 0 ? "Votar positivo" : "Votar negativo";
    boton.textContent = simbolo;
    boton.addEventListener("click", () => votar(m, valor));
    return boton;
}

function tarjetaMazmorra(m) {
    const articulo = document.createElement("article");
    articulo.className = "mazmorra";
    if (esMia(m)) articulo.classList.add("mia");

    const cabecera = document.createElement("div");
    cabecera.className = "mazmorra-cabecera";
    const titulo = document.createElement("h3");
    titulo.textContent = m.nombre;
    const id = document.createElement("span");
    id.className = "mazmorra-id";
    id.textContent = `#${m.id}`;
    cabecera.append(titulo, id);

    const meta = document.createElement("p");
    meta.className = "mazmorra-meta";
    meta.textContent = `por ${nombreCreador(m)}`;

    const votos = document.createElement("div");
    votos.className = "mazmorra-votos";
    votos.append(botonVoto(m, 1, "▲"), botonVoto(m, -1, "▼"));

    const puntos = document.createElement("span");
    puntos.className = "puntuacion";
    puntos.textContent = `${puntuacion(m) > 0 ? "+" : ""}${puntuacion(m)}`;
    puntos.title = "Puntuación = positivos − negativos";
    votos.appendChild(puntos);

    const detalle = document.createElement("span");
    detalle.className = "votos-detalle";
    detalle.textContent = `${m.upvotes} ↑ / ${m.downvotes} ↓`;
    votos.appendChild(detalle);

    const acciones = document.createElement("div");
    acciones.className = "mazmorra-acciones";

    const jugar = document.createElement("button");
    jugar.className = "principal";
    jugar.textContent = "Jugar";
    jugar.addEventListener("click", () => empezar(m.id));
    acciones.appendChild(jugar);

    if (esMia(m)) {
        const editar = document.createElement("a");
        editar.className = "enlace-boton";
        editar.href = `editor.html?id=${m.id}`;
        editar.textContent = "Editar";
        acciones.appendChild(editar);

        const borrar = document.createElement("button");
        borrar.className = "borrar";
        borrar.textContent = "Borrar";
        borrar.addEventListener("click", () => borrarMazmorra(m));
        acciones.appendChild(borrar);
    }

    articulo.append(cabecera, meta, votos, acciones);
    return articulo;
}

async function votar(m, valor) {
    try {
        const actualizada = await api.votar(m.id, valor);
        Object.assign(m, actualizada);
        renderLista();
        mensaje(valor > 0 ? `Voto positivo en «${m.nombre}».` : `Voto negativo en «${m.nombre}».`);
    } catch (e) {
        mensaje(e.message, true);
    }
}

async function borrarMazmorra(m) {
    const aviso = `¿Eliminar «${m.nombre}»? También se borrarán su mapa y sus partidas. `
        + "Esta acción no se puede deshacer.";
    if (!confirm(aviso)) return;
    try {
        await api.eliminarMazmorra(m.id);
        mensaje(`Mazmorra «${m.nombre}» eliminada.`);
        await cargarMazmorras();
    } catch (e) {
        mensaje(e.message, true);
    }
}

filtroCreador.addEventListener("change", cargarMazmorras);
ordenMazmorras.addEventListener("change", renderLista);
buscarMazmorra.addEventListener("input", renderLista);

// ---------- Partidas abiertas ----------

const listaJuegos = document.getElementById("listaJuegos");
const estadoJuegos = document.getElementById("estadoJuegos");

let juegos = [];
let cargandoJuegos = false;

function nombreMazmorra(id) {
    return nombresMazmorras.get(Number(id)) ?? `Mazmorra #${id}`;
}

function tarjetaJuego(j) {
    const articulo = document.createElement("article");
    articulo.className = "mazmorra juego-abierto";

    const cabecera = document.createElement("div");
    cabecera.className = "mazmorra-cabecera";
    const titulo = document.createElement("h3");
    titulo.textContent = nombreMazmorra(j.mazmorra);
    const id = document.createElement("span");
    id.className = "mazmorra-id";
    id.textContent = `Partida #${j.id}`;
    cabecera.append(titulo, id);

    const meta = document.createElement("p");
    meta.className = "mazmorra-meta";
    meta.textContent = `Mazmorra #${j.mazmorra}`;

    const acciones = document.createElement("div");
    acciones.className = "mazmorra-acciones";
    const continuar = document.createElement("button");
    continuar.className = "principal";
    continuar.textContent = "Continuar";
    continuar.addEventListener("click", () => continuarJuego(j.id));
    acciones.appendChild(continuar);

    const borrar = document.createElement("button");
    borrar.className = "borrar";
    borrar.textContent = "Eliminar";
    borrar.addEventListener("click", () => borrarJuego(j));
    acciones.appendChild(borrar);

    articulo.append(cabecera, meta, acciones);
    return articulo;
}

function renderJuegos() {
    listaJuegos.replaceChildren();
    if (!juegos.length) {
        const vacio = document.createElement("p");
        vacio.className = "ayuda vacio";
        vacio.textContent = "No tienes partidas abiertas. Elige una mazmorra para empezar.";
        listaJuegos.appendChild(vacio);
        return;
    }
    for (const j of juegos) listaJuegos.appendChild(tarjetaJuego(j));
}

async function cargarJuegos() {
    if (cargandoJuegos) return;
    cargandoJuegos = true;
    estadoJuegos.textContent = "Cargando partidas…";
    try {
        juegos = await api.listarJuegos();
        estadoJuegos.textContent = "";
    } catch (e) {
        juegos = [];
        estadoJuegos.textContent = e.message;
    } finally {
        cargandoJuegos = false;
        renderJuegos();
    }
}

async function continuarJuego(id) {
    const errorInicio = document.getElementById("errorInicio");
    errorInicio.textContent = "";
    try {
        mostrarPartida(await api.getJuego(id));
    } catch (e) {
        errorInicio.textContent = e.message;
    }
}

async function borrarJuego(j) {
    const aviso = `¿Eliminar la partida #${j.id} de «${nombreMazmorra(j.mazmorra)}»? `
        + "Esta acción no se puede deshacer.";
    if (!confirm(aviso)) return;
    try {
        await api.eliminarJuego(j.id);
        mensaje(`Partida #${j.id} eliminada.`);
        await cargarJuegos();
    } catch (e) {
        mensaje(e.message, true);
    }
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
    let danoRecibido = 0;
    if (yoAntes && yoDespues) {
        const dano = (yoAntes.salud ?? 0) - (yoDespues.salud ?? 0);
        if (dano > 0) {
            danoRecibido = dano;
            eventos.push(`Has recibido ${dano} de daño.`);
        }
        if (!estado.terminado && accion.startsWith("MOV")
                && yoAntes.posx === yoDespues.posx && yoAntes.posy === yoDespues.posy) {
            eventos.push("Algo bloquea el paso.");
        }
    }
    const enemigoDerrotado = contarEnemigos(antes) > contarEnemigos(nuevo);
    if (enemigoDerrotado) {
        eventos.push("Enemigo derrotado.");
    }
    if (estadoNuevo === "VICTORIA") {
        eventos.push("¡Victoria! Has superado la mazmorra.");
    } else if (estadoNuevo === "DERROTA") {
        eventos.push("Has caído. La partida ha terminado.");
    }

    mensaje(eventos.join(" "));
    dibujar();
    pintarHud();

    if (danoRecibido > 0) destelloCanvas("golpe");
    else if (enemigoDerrotado || estadoNuevo === "VICTORIA") destelloCanvas("brillo");

    if (estado.terminado) {
        const final = estadoNuevo;
        setTimeout(() => {
            if (estado.juego === nuevo) mostrarFin(final);
        }, 240);
    }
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
    ocultarFin();
    canvas.classList.remove("golpe", "brillo");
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
    if (fin !== "JUGANDO") {
        setTimeout(() => {
            if (estado.juego === juego) mostrarFin(fin);
        }, 300);
    }
}

async function empezar(mazmorra) {
    const errorInicio = document.getElementById("errorInicio");
    errorInicio.textContent = "";
    ocultarFin();

    if (!Number.isInteger(mazmorra) || mazmorra <= 0) {
        errorInicio.textContent = "Id de mazmorra no válido.";
        return;
    }
    if (!usuarioId()) {
        location.href = "/";
        return;
    }
    try {
        mostrarPartida(await api.crearJuego(mazmorra));
    } catch (e) {
        errorInicio.textContent = e.message;
    }
}

document.getElementById("formJuego").addEventListener("submit", (ev) => {
    ev.preventDefault();
    empezar(Number(document.getElementById("idMazmorra").value));
});

function volverAlInicio() {
    ocultarFin();
    estado.juego = null;
    estado.terminado = false;
    document.getElementById("partida").classList.add("oculto");
    document.getElementById("inicio").classList.remove("oculto");
    document.getElementById("infoCelda").textContent = "";
    history.replaceState(null, "", location.pathname);
    mensaje("");
    cargarMazmorras();
    cargarJuegos();
}

document.getElementById("salir").addEventListener("click", volverAlInicio);
document.getElementById("eliminarPartida").addEventListener("click", async () => {
    const juego = estado.juego;
    if (!juego) return;
    if (!confirm(`¿Eliminar la partida #${juego.id}? Esta acción no se puede deshacer.`)) return;
    try {
        await api.eliminarJuego(juego.id);
        volverAlInicio();
        mensaje(`Partida #${juego.id} eliminada.`);
    } catch (e) {
        mensaje(e.message, true);
    }
});
document.getElementById("finVolver").addEventListener("click", volverAlInicio);
document.getElementById("finReintentar").addEventListener("click", () => {
    const mazmorra = estado.juego?.mazmorra;
    ocultarFin();
    if (mazmorra) empezar(mazmorra);
});

finModal.addEventListener("click", (ev) => {
    if (ev.target === finModal) volverAlInicio();
});

document.addEventListener("keydown", (ev) => {
    if (ev.key === "Escape" && !finModal.classList.contains("oculto")) {
        ev.preventDefault();
        volverAlInicio();
    }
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

    montarPerfil();

    await cargarMazmorras();
    await cargarJuegos();

    const params = new URLSearchParams(location.search);
    const idMazmorra = params.get("mazmorra");
    if (idMazmorra) {
        document.getElementById("idMazmorra").value = idMazmorra;
    }
    // Recuperar una partida en curso (?juego=id) o empezar la mazmorra pedida (?mazmorra=id).
    if (params.get("juego")) {
        api.getJuego(params.get("juego"))
            .then(mostrarPartida)
            .catch((e) => mensaje(e.message, true));
    } else if (idMazmorra) {
        empezar(Number(idMazmorra));
    }
}

arrancar();
