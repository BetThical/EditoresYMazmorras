// Capa única de comunicación con la API. Único sitio que sabe dónde están los endpoints
// y cómo se pass la identidad (cabecera X-Usuario-Id guardada en localStorage por el alta).

function usuarioId() {
    return localStorage.getItem("usuarioId");
}

async function peticion(url, opciones = {}) {
    const res = await fetch(url, {
        ...opciones,
        headers: {
            "Content-Type": "application/json",
            "X-Usuario-Id": usuarioId() || "",
            ...opciones.headers,
        },
    });
    if (!res.ok) {
        const cuerpo = await res.json().catch(() => ({}));
        throw new Error(cuerpo.message || cuerpo.error || `Error ${res.status}`);
    }
    return res.status === 204 ? null : res.json();
}

export const api = {
    estaIdentificado: () => !!usuarioId(),

    crearUsuario: (nombre) =>
        peticion("/usuarios", { method: "POST", body: JSON.stringify({ nombre }) }),

    crearMazmorra: (nombre) =>
        peticion("/mazmorras", { method: "POST", body: JSON.stringify({ nombre }) }),

    getMazmorra: (id) => peticion(`/mazmorras/${id}`),

    guardarMapa: (id, celdas) =>
        peticion(`/mazmorras/${id}/mapa`, {
            method: "PUT",
            body: JSON.stringify({ celdas }),
        }),

    votar: (id, valor) =>
        peticion(`/mazmorras/${id}/votos`, {
            method: "POST",
            body: JSON.stringify({ valor }),
        }),

    crearJuego: (mazmorra, usuario) =>
        peticion("/juegos", {
            method: "POST",
            body: JSON.stringify({ mazmorra, usuario }),
        }),

    getJuego: (id) => peticion(`/juegos/${id}`),

    // Una acción = un turno; el cuerpo es el nombre del TipoAccion ("MOVU", "ATD"...).
    accionJugador: (idJuego, idJugador, accion) =>
        peticion(`/juegos/${idJuego}/jugadores/${idJugador}`, {
            method: "PATCH",
            body: JSON.stringify(accion),
        }),
};
