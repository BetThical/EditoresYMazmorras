// Nombres legibles y clasificación de las casillas (TipoElemento del backend).
// Compartido por el editor y la pantalla de juego para no duplicar listas.

export const NOMBRES = {
    SUELO: "Suelo",
    MURO: "Muro",
    PUERTA: "Puerta",
    COFRE: "Cofre",
    TRAMPA: "Trampa",
    ENTRADA: "Entrada",
    SALIDA: "Salida",
    ESCALERA: "Escalera",
    ZOMBI: "Zombi",
    GELATINA: "Gelatina",
    BRUJO: "Brujo",
    ZOMBIBRONCE: "Zombi de bronce",
    GELATINABRONCE: "Gelatina de bronce",
    BRUJOBRONCE: "Brujo de bronce",
    ZOMBIPLATA: "Zombi de plata",
    GELATINAPLATA: "Gelatina de plata",
    BRUJOPLATA: "Brujo de plata",
    ZOMBIORO: "Zombi de oro",
    GELATINAORO: "Gelatina de oro",
    BRUJOORO: "Brujo de oro",
};

const ENEMIGOS = new Set([
    "ZOMBI", "GELATINA", "BRUJO",
    "ZOMBIBRONCE", "GELATINABRONCE", "BRUJOBRONCE",
    "ZOMBIPLATA", "GELATINAPLATA", "BRUJOPLATA",
    "ZOMBIORO", "GELATINAORO", "BRUJOORO",
]);

export function esEnemigo(tipo) {
    return ENEMIGOS.has(tipo);
}

export function nombre(tipo) {
    return NOMBRES[tipo] || tipo;
}
