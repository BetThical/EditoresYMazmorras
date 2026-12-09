// Editor visual de mazmorras. Estado en memoria + render en un solo canvas.
// Ser serialization de ida y vuelta con CeldaDTO { x, y, planta, tipo, objetos }.

import { api } from "./api.js";
import { montarPerfil } from "./perfil.js";
import { sellarSprite, sprites } from "./sprites.js";
import { OBJETOS, descripcion } from "./objetos.js";
import { nombre } from "./tipos.js";

// Sin JWT no se puede editar; volver al login.
if (!api.estaIdentificado()) {
    location.replace("/");
}
montarPerfil();

// ---------- Constantes ----------

const TAM_CELDA = 32;
const ANCHO = 15;   // celdas por fila
const ALTO = 15;    // celdas por columna

// Paleta: los tipos que existen en el backend (TipoElemento).
// Tras las casillas básicas van los enemigos: familia (zombi/gelatina/brujo) x nivel.
const TIPOS = [
    "SUELO", "MURO", "PUERTA", "COFRE", "TRAMPA", "ENTRADA", "SALIDA", "ESCALERA",
    "ZOMBI", "GELATINA", "BRUJO",
    "ZOMBIBRONCE", "GELATINABRONCE", "BRUJOBRONCE",
    "ZOMBIPLATA", "GELATINAPLATA", "BRUJOPLATA",
    "ZOMBIORO", "GELATINAORO", "BRUJOORO",
];

const COLORES = {
    VACIO: "#1a1c22",
    SUELO: "#4a4e5a",
    MURO: "#151720",
    PUERTA: "#a8743a",
    COFRE: "#c9a227",
    TRAMPA: "#a03a3a",
    ENTRADA: "#3aa06a",
    SALIDA: "#7a3aa0",
};

// ---------- Estado ----------

// plantas[i] = { celdas: Map "x,y" -> tipo, cofres: Map "x,y" -> [objetos] }
const estado = {
    id: null,
    nombre: "",
    plantaActual: 0,
    plantas: [nuevaPlanta()],
    herramienta: "SUELO",
};

function nuevaPlanta() {
    return { celdas: new Map(), cofres: new Map() };
}

function clave(x, y) {
    return `${x},${y}`;
}

function planta() {
    return estado.plantas[estado.plantaActual];
}

// ---------- Render ----------

const canvas = document.getElementById("lienzo");
const ctx = canvas.getContext("2d");
canvas.width = ANCHO * TAM_CELDA;
canvas.height = ALTO * TAM_CELDA;

function dibujar() {
    ctx.fillStyle = COLORES.VACIO;
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    const p = planta();
    for (let x = 0; x < ANCHO; x++) {
        for (let y = 0; y < ALTO; y++) {
            const tipo = p.celdas.get(clave(x, y));
            if (tipo) {
                sellarSprite(ctx, tipo, x, y, TAM_CELDA);
            }
            // rejilla
            ctx.strokeStyle = "rgba(255,255,255,0.06)";
            ctx.strokeRect(x * TAM_CELDA, y * TAM_CELDA, TAM_CELDA, TAM_CELDA);
        }
    }

    // marca en los cofres con botín (un puntito)
    ctx.fillStyle = "#fff";
    for (const claveCofre of p.cofres.keys()) {
        const [x, y] = claveCofre.split(",").map(Number);
        ctx.beginPath();
        ctx.arc(x * TAM_CELDA + TAM_CELDA / 2, y * TAM_CELDA + TAM_CELDA / 2, 3, 0, Math.PI * 2);
        ctx.fill();
    }

    // etiqueta de la planta
    ctx.fillStyle = "rgba(255,255,255,0.85)";
    ctx.font = "14px monospace";
    ctx.fillText(`Planta ${estado.plantaActual + 1}/${estado.plantas.length}`, 8, 18);
}

// ---------- Interacción ----------

function celdaDeEvento(ev) {
    const rect = canvas.getBoundingClientRect();
    const x = Math.floor((ev.clientX - rect.left) / (rect.width / ANCHO));
    const y = Math.floor((ev.clientY - rect.top) / (rect.height / ALTO));
    if (x < 0 || y < 0 || x >= ANCHO || y >= ALTO) return null;
    return { x, y };
}

function pintar(ev) {
    const celda = celdaDeEvento(ev);
    if (!celda) return;
    const p = planta();
    const k = clave(celda.x, celda.y);

    if (estado.herramienta === "BORRAR") {
        p.celdas.delete(k);
        p.cofres.delete(k);
    } else if (estado.herramienta === "COFRE") {
        // segundo click sobre un cofre existente → editar su botín
        if (p.celdas.get(k) === "COFRE" && p.cofres.has(k)) {
            editarBotin(k);
            return;
        }
        elegirBotin([]).then((objetos) => {
            if (objetos === null) return; // cancelado
            p.celdas.set(k, "COFRE");
            p.cofres.set(k, objetos);
            dibujar();
        });
    } else {
        p.celdas.set(k, estado.herramienta);
        if (estado.herramienta !== "COFRE") p.cofres.delete(k);
    }
    dibujar();
}

// Devuelve la lista de ids elegidos con checkboxes, o null si se cancela.
function elegirBotin(actuales) {
    return new Promise((resolver) => {
        const dialogo = document.getElementById("dialogoBotin");
        const lista = document.getElementById("listaBotin");
        lista.replaceChildren();
        for (const o of OBJETOS) {
            const etiqueta = document.createElement("label");
            etiqueta.className = "botin-item";
            const caja = document.createElement("input");
            caja.type = "checkbox";
            caja.value = o.id;
            caja.checked = actuales.includes(o.id);
            etiqueta.append(caja, ` ${o.nombre}`);
            const efecto = document.createElement("small");
            efecto.textContent = descripcion(o);
            efecto.className = "efecto";
            etiqueta.append(efecto);
            lista.appendChild(etiqueta);
        }

        function cerrar(res) {
            dialogo.classList.add("oculto");
            resolver(res);
        }

        document.getElementById("btnBotinOk").onclick = () => {
            cerrar([...lista.querySelectorAll("input:checked")].map((c) => c.value));
        };
        document.getElementById("btnBotinCancelar").onclick = () => cerrar(null);

        dialogo.classList.remove("oculto");
    });
}

async function editarBotin(k) {
    const p = planta();
    const objetos = await elegirBotin(p.cofres.get(k) || []);
    if (objetos === null) return;
    if (objetos.length === 0) {
        p.cofres.delete(k);
        p.celdas.delete(k);
    } else {
        p.cofres.set(k, objetos);
    }
    dibujar();
}

let ratonPulsado = false;
canvas.addEventListener("mousedown", (ev) => { ratonPulsado = true; pintar(ev); });
canvas.addEventListener("mousemove", (ev) => { if (ratonPulsado) pintar(ev); });
window.addEventListener("mouseup", () => { ratonPulsado = false; });

// ---------- Herramientas ----------

const paleta = document.getElementById("paleta");
for (const tipo of [...TIPOS, "BORRAR"]) {
    const boton = document.createElement("button");
    boton.textContent = tipo === "BORRAR" ? "Borrar" : nombre(tipo);
    boton.className = "herramienta";
    boton.dataset.tipo = tipo;
    if (tipo !== "BORRAR") {
        // miniatura del sprite en vez de un chip de color plano
        const mini = document.createElement("canvas");
        mini.width = 16;
        mini.height = 16;
        mini.getContext("2d").imageSmoothingEnabled = false;
        mini.getContext("2d").drawImage(sprites[tipo], 0, 0);
        mini.className = "muestra";
        boton.prepend(mini);
    }
    boton.addEventListener("click", () => {
        estado.herramienta = tipo;
        paleta.querySelectorAll(".herramienta").forEach((b) => b.classList.toggle("activa", b === boton));
    });
    paleta.appendChild(boton);
}
paleta.querySelector("[data-tipo=SUELO]").classList.add("activa");

// ---------- Plantas ----------

document.getElementById("plantaAnterior").addEventListener("click", () => {
    if (estado.plantaActual > 0) { estado.plantaActual--; dibujar(); }
});
document.getElementById("plantaSiguiente").addEventListener("click", () => {
    if (estado.plantaActual === estado.plantas.length - 1) estado.plantas.push(nuevaPlanta());
    estado.plantaActual++;
    dibujar();
});

// ---------- Serialización ----------

function aCeldasDTO() {
    const celdas = [];
    estado.plantas.forEach((p, plantaIdx) => {
        for (const [k, tipo] of p.celdas) {
            const [x, y] = k.split(",").map(Number);
            celdas.push({
                x, y, planta: plantaIdx, tipo,
                objetos: tipo === "COFRE" ? (p.cofres.get(k) || []) : null,
            });
        }
    });
    return celdas;
}

function desdeDetalle(detalle) {
    estado.id = detalle.id;
    estado.nombre = detalle.nombre;
    estado.plantas = [nuevaPlanta()];
    estado.plantaActual = 0;
    for (const c of detalle.celdas || []) {
        while (estado.plantas.length <= c.planta) estado.plantas.push(nuevaPlanta());
        const p = estado.plantas[c.planta];
        const k = clave(c.x, c.y);
        p.celdas.set(k, c.tipo);
        if (c.tipo === "COFRE" && c.objetos) p.cofres.set(k, c.objetos);
    }
}

// ---------- Acciones ----------

function mostrarError(ev) {
    document.getElementById("mensaje").textContent = ev.message;
    document.getElementById("mensaje").classList.add("error");
}
function mensajeOk(texto) {
    document.getElementById("mensaje").textContent = texto;
    document.getElementById("mensaje").classList.remove("error");
}

document.getElementById("nueva").addEventListener("click", async () => {
    const nombre = prompt("Nombre de la mazmorra:");
    if (!nombre) return;
    try {
        const mazmorra = await api.crearMazmorra(nombre);
        estado.id = mazmorra.id;
        estado.nombre = nombre;
        // estado limpio: mapa vacío listo para pintar
        estado.plantas = [nuevaPlanta()];
        estado.plantaActual = 0;
        history.replaceState(null, "", `?id=${mazmorra.id}`);
        mensajeOk(`Mazmorra #${mazmorra.id} creada. ¡Pinta!`);
        dibujar();
    } catch (ev) { mostrarError(ev); }
});

document.getElementById("cargar").addEventListener("click", async () => {
    const id = prompt("Id de la mazmorra:");
    if (!id) return;
    try {
        desdeDetalle(await api.getMazmorra(id));
        history.replaceState(null, "", `?id=${id}`);
    } catch (ev) { mostrarError(ev); }
    dibujar();
});

document.getElementById("guardar").addEventListener("click", async () => {
    if (!estado.id) { mostrarError(new Error("Crea o carga una mazmorra primero.")); return; }
    try {
        await api.guardarMapa(estado.id, aCeldasDTO());
        mensajeOk("Mapa guardado.");
    } catch (ev) { mostrarError(ev); }
});

// Atajo al modo jugar con la mazmorra actual (se juega la versión guardada).
document.getElementById("jugar").addEventListener("click", (ev) => {
    if (!estado.id) {
        ev.preventDefault();
        mostrarError(new Error("Crea o carga una mazmorra primero."));
        return;
    }
    ev.currentTarget.href = `jugar.html?mazmorra=${estado.id}`;
});

// ---------- Arranque ----------

// Si la URL trae ?id=..., cargar esa mazmorra directamente.
const params = new URLSearchParams(location.search);
if (params.get("id")) {
    api.getMazmorra(params.get("id")).then(desdeDetalle).catch(mostrarError).finally(dibujar);
}
dibujar();
