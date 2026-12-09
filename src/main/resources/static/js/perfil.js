// Menú de perfil compartido por todas las páginas con sesión iniciada.
// Inyecta un botón en la cabecera y un diálogo con dos formularios:
// datos de la cuenta (usuario + apodo) y cambio de contraseña.

import { api } from "./api.js";

const ID_BOTON = "botonPerfil";

export function montarPerfil({ alActualizar } = {}) {
    if (!api.estaIdentificado()) return;
    if (document.getElementById(ID_BOTON)) return;

    const header = document.querySelector("header");
    if (!header) return;

    const boton = document.createElement("button");
    boton.id = ID_BOTON;
    boton.type = "button";
    boton.className = "boton-perfil";
    boton.textContent = "Perfil";

    const capa = document.createElement("div");
    capa.id = "dialogoPerfil";
    capa.className = "dialogo oculto";
    capa.innerHTML = `
        <div class="dialogo-contenido perfil" role="dialog" aria-modal="true" aria-labelledby="perfilTitulo">
            <h2 id="perfilTitulo">Tu perfil</h2>

            <form id="formPerfilDatos" class="formulario">
                <label class="campo">Nombre de usuario
                    <input id="perfilUsuario" autocomplete="username" minlength="3" maxlength="32" required>
                </label>
                <label class="campo">Apodo
                    <input id="perfilNombre" autocomplete="nickname" maxlength="32">
                </label>
                <button type="submit">Guardar datos</button>
            </form>
            <p id="perfilAvisoDatos" class="ayuda" role="status"></p>

            <hr class="perfil-separador">

            <h2>Cambiar contraseña</h2>
            <form id="formPerfilPassword" class="formulario">
                <label class="campo">Contraseña actual
                    <input id="perfilPasswordActual" type="password" autocomplete="current-password" required>
                </label>
                <label class="campo">Contraseña nueva
                    <input id="perfilPasswordNueva" type="password" autocomplete="new-password"
                           minlength="8" maxlength="72" required>
                </label>
                <label class="campo">Repite la nueva
                    <input id="perfilPasswordRepite" type="password" autocomplete="new-password"
                           minlength="8" maxlength="72" required>
                </label>
                <button type="submit">Cambiar contraseña</button>
            </form>
            <p id="perfilAvisoPassword" class="ayuda" role="status"></p>

            <div class="dialogo-acciones">
                <button id="perfilCerrar" type="button">Cerrar</button>
            </div>
        </div>`;

    const identidad = document.getElementById("identidad");
    if (identidad) {
        header.insertBefore(boton, identidad);
    } else {
        header.append(boton);
    }
    document.body.append(capa);

    const el = (id) => capa.querySelector(`#${id}`);

    function aviso(id, texto, esError = false) {
        const p = el(id);
        p.textContent = texto;
        p.classList.toggle("error", esError);
    }

    function limpiarAvisos() {
        aviso("perfilAvisoDatos", "");
        aviso("perfilAvisoPassword", "");
    }

    function abrir() {
        limpiarAvisos();
        api.me()
            .then((usuario) => {
                el("perfilUsuario").value = usuario.username;
                el("perfilNombre").value = usuario.nombre || "";
                capa.classList.remove("oculto");
                el("perfilUsuario").focus();
            })
            .catch((e) => alert(e.message));
    }

    function cerrar() {
        capa.classList.add("oculto");
    }

    boton.addEventListener("click", abrir);
    el("perfilCerrar").addEventListener("click", cerrar);
    capa.addEventListener("click", (ev) => {
        if (ev.target === capa) cerrar();
    });
    document.addEventListener("keydown", (ev) => {
        if (ev.key === "Escape" && !capa.classList.contains("oculto")) cerrar();
    });

    el("formPerfilDatos").addEventListener("submit", async (ev) => {
        ev.preventDefault();
        try {
            // Se envían ambos; el servidor ignora lo que no cambia.
            const res = await api.actualizarPerfil({
                username: el("perfilUsuario").value.trim(),
                nombre: el("perfilNombre").value.trim(),
            });
            // Si cambió el username, el token anterior ya no identifica al usuario.
            if (res.tokens) api.guardarTokens(res.tokens);
            el("perfilUsuario").value = res.usuario.username;
            el("perfilNombre").value = res.usuario.nombre || "";
            alActualizar?.(res.usuario);
            aviso("perfilAvisoDatos", "Datos guardados.");
        } catch (e) {
            aviso("perfilAvisoDatos", e.message, true);
        }
    });

    el("formPerfilPassword").addEventListener("submit", async (ev) => {
        ev.preventDefault();
        const actual = el("perfilPasswordActual").value;
        const nueva = el("perfilPasswordNueva").value;
        if (nueva !== el("perfilPasswordRepite").value) {
            aviso("perfilAvisoPassword", "La contraseña nueva y su repetición no coinciden.", true);
            return;
        }
        try {
            const tokens = await api.cambiarPassword(actual, nueva);
            // El cambio revoca las demás sesiones; esta se queda con tokens nuevos.
            api.guardarTokens(tokens);
            el("perfilPasswordActual").value = "";
            el("perfilPasswordNueva").value = "";
            el("perfilPasswordRepite").value = "";
            aviso("perfilAvisoPassword", "Contraseña actualizada. Las demás sesiones se han cerrado.");
        } catch (e) {
            aviso("perfilAvisoPassword", e.message, true);
        }
    });
}
