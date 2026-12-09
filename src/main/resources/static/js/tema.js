// Selector de tema claro/oscuro compartido por las tres páginas.
// El tema inicial se fija en un script del <head> para evitar parpadeos.
(function () {
    const raiz = document.documentElement;
    const boton = document.getElementById("botonTema");
    if (!boton) return;

    function pintarBoton() {
        const oscuro = raiz.dataset.tema === "oscuro";
        boton.textContent = oscuro ? "Claro" : "Oscuro";
        boton.title = oscuro ? "Cambiar a tema claro" : "Cambiar a tema oscuro";
        boton.setAttribute("aria-pressed", oscuro ? "true" : "false");
    }

    boton.addEventListener("click", () => {
        const oscuro = raiz.dataset.tema === "oscuro";
        raiz.dataset.tema = oscuro ? "claro" : "oscuro";
        localStorage.setItem("tema", raiz.dataset.tema);
        pintarBoton();
    });

    pintarBoton();
})();
