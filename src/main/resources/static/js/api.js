// Capa única de comunicación con la API. Gestiona el JWT (Authorization: Bearer),
// el refresh token y el usuario actual; ninguna otra parte del frontend habla HTTP.

const CLAVE_ACCESO = "accessToken";
const CLAVE_REFRESH = "refreshToken";
const CLAVE_USUARIO = "usuarioId";

function tokenAcceso() {
    return localStorage.getItem(CLAVE_ACCESO);
}

function tokenRefresh() {
    return localStorage.getItem(CLAVE_REFRESH);
}

function guardarTokens(datos) {
    localStorage.setItem(CLAVE_ACCESO, datos.token);
    localStorage.setItem(CLAVE_REFRESH, datos.refreshToken);
}

function limpiarSesion() {
    localStorage.removeItem(CLAVE_ACCESO);
    localStorage.removeItem(CLAVE_REFRESH);
    localStorage.removeItem(CLAVE_USUARIO);
}

// Evita lanzar varios /auth/refresh a la vez si varias peticiones reciben 401.
let refrescoEnCurso = null;

function refrescarSesion() {
    const refresh = tokenRefresh();
    if (!refresh) return Promise.resolve(false);
    if (!refrescoEnCurso) {
        refrescoEnCurso = fetch("/auth/refresh", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ refreshToken: refresh }),
        })
            .then(async (res) => {
                if (!res.ok) return false;
                guardarTokens(await res.json());
                return true;
            })
            .catch(() => false)
            .finally(() => { refrescoEnCurso = null; });
    }
    return refrescoEnCurso;
}

function sesionCaducada() {
    limpiarSesion();
    const publica = location.pathname === "/" || location.pathname === "/index.html";
    if (!publica) {
        location.href = "/";
    }
}

async function peticion(url, opciones = {}, reintentar = true) {
    const cabeceras = { "Content-Type": "application/json", ...opciones.headers };
    if (tokenAcceso()) {
        cabeceras.Authorization = `Bearer ${tokenAcceso()}`;
    }

    const res = await fetch(url, { ...opciones, headers: cabeceras });

    // Access token caducado: se intenta renovar una sola vez.
    if (res.status === 401 && reintentar) {
        if (await refrescarSesion()) {
            return peticion(url, opciones, false);
        }
        sesionCaducada();
    }

    if (!res.ok) {
        const cuerpo = await res.json().catch(() => ({}));
        throw new Error(cuerpo.error || cuerpo.message || `Error ${res.status}`);
    }
    return res.status === 204 ? null : res.json();
}

export const api = {
    estaIdentificado: () => !!tokenAcceso(),
    usuarioId: () => localStorage.getItem(CLAVE_USUARIO),
    guardarUsuarioId: (id) => localStorage.setItem(CLAVE_USUARIO, id),
    limpiarSesion,

    // --- Autenticación (sin reintento: un 401 aquí son credenciales malas) ---
    // nombre = apodo visible (opcional); si no se pasa, el servidor usa el username.
    registro: (username, email, password, nombre) =>
        peticion("/auth/rexistro", {
            method: "POST",
            body: JSON.stringify({ username, email, password, nombre }),
        }, false),

    // Cambia usuario y/o apodo. Devuelve {usuario, tokens}; tokens solo si cambió el username.
    actualizarPerfil: (datos) =>
        peticion("/usuarios/me", { method: "PATCH", body: JSON.stringify(datos) }),

    cambiarPassword: (passwordActual, passwordNueva) =>
        peticion("/usuarios/me/password", {
            method: "PATCH",
            body: JSON.stringify({ passwordActual, passwordNueva }),
        }),

    guardarTokens,

    login: async (username, password) => {
        const datos = await peticion("/auth/login", {
            method: "POST",
            body: JSON.stringify({ username, password }),
        }, false);
        guardarTokens(datos);
        return datos;
    },

    me: () => peticion("/auth/me"),

    logout: async () => {
        const refresh = tokenRefresh();
        try {
            if (refresh) {
                await peticion("/auth/logout", {
                    method: "POST",
                    body: JSON.stringify({ refreshToken: refresh }),
                }, false);
            }
        } finally {
            limpiarSesion();
        }
    },

    // --- Editor ---
    crearMazmorra: (nombre) =>
        peticion("/mazmorras", { method: "POST", body: JSON.stringify({ nombre }) }),

    listarMazmorras: (creador) =>
        peticion(creador ? `/mazmorras?creador=${encodeURIComponent(creador)}` : "/mazmorras"),

    eliminarMazmorra: (id) => peticion(`/mazmorras/${id}`, { method: "DELETE" }),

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

    // --- Juego ---
    // Solo devuelve las partidas del usuario autenticado (lo filtra el backend).
    listarJuegos: () => peticion("/juegos"),

    crearJuego: (mazmorra) =>
        peticion("/juegos", { method: "POST", body: JSON.stringify({ mazmorra }) }),

    eliminarJuego: (id) => peticion(`/juegos/${id}`, { method: "DELETE" }),

    getJuego: (id) => peticion(`/juegos/${id}`),

    // Una acción = un turno; el cuerpo es el nombre del TipoAccion ("MOVU", "ATD"...).
    accionJugador: (idJuego, idJugador, accion) =>
        peticion(`/juegos/${idJuego}/jugadores/${idJugador}`, {
            method: "PATCH",
            body: JSON.stringify(accion),
        }),
};
