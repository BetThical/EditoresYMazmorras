// Sprites pixel-art 16x16 dibujados de cero por código (asset original, sin copyright).
// Cada tipo se pinta una vez en un canvas oculto y luego se sella (blit) en el lienzo,
// escalado sin suavizado para que queden pixelados bonitos.

function canvas16() {
    const c = document.createElement("canvas");
    c.width = 16;
    c.height = 16;
    return c;
}

function px(ctx, x, y, color, ancho = 1, alto = 1) {
    ctx.fillStyle = color;
    ctx.fillRect(x, y, ancho, alto);
}

// ---------- Enemigos ----------
// Misma silueta por familia; el nivel (normal/bronce/plata/oro) cambia los colores.
// El fondo imita el suelo para que la casilla siga pareciendo transitable.

const FONDO_SUELO = "#4a4e5a";

function pintorZombi(armadura) {
    return (ctx) => {
        px(ctx, 0, 0, FONDO_SUELO, 16, 16);
        // piernas
        px(ctx, 4, 11, "#3d5233", 3, 5);
        px(ctx, 9, 11, "#3d5233", 3, 5);
        // torso con la armadura del nivel
        px(ctx, 3, 6, "#5f8f47", 10, 6);
        px(ctx, 4, 7, armadura, 8, 4);
        // brazos extendidos y manos
        px(ctx, 0, 7, "#5f8f47", 4, 2);
        px(ctx, 12, 7, "#5f8f47", 4, 2);
        px(ctx, 0, 8, "#6aa84f", 2, 1);
        px(ctx, 14, 8, "#6aa84f", 2, 1);
        // cabeza con pelo, ojos rojos y boca
        px(ctx, 4, 1, "#6aa84f", 8, 5);
        px(ctx, 4, 1, "#3f5a33", 8, 1);
        px(ctx, 5, 2, "#1f2e18", 2, 2);
        px(ctx, 9, 2, "#1f2e18", 2, 2);
        px(ctx, 5, 2, "#c0392b", 1, 1);
        px(ctx, 9, 2, "#c0392b", 1, 1);
        px(ctx, 6, 4, "#2a3d21", 4, 1);
    };
}

function pintorGelatina(cuerpo, brillo) {
    return (ctx) => {
        px(ctx, 0, 0, FONDO_SUELO, 16, 16);
        // masa gelatinosa
        px(ctx, 4, 2, cuerpo, 8, 2);
        px(ctx, 3, 4, cuerpo, 10, 2);
        px(ctx, 2, 6, cuerpo, 12, 6);
        px(ctx, 3, 12, cuerpo, 10, 2);
        px(ctx, 5, 14, cuerpo, 6, 1);
        // brillos húmedos
        px(ctx, 5, 5, brillo, 2, 2);
        px(ctx, 11, 10, brillo, 1, 1);
        px(ctx, 9, 3, brillo, 1, 1);
        // ojos saltones y boca
        px(ctx, 6, 7, "#1a1c22", 2, 2);
        px(ctx, 10, 7, "#1a1c22", 2, 2);
        px(ctx, 6, 7, "#ffffff", 1, 1);
        px(ctx, 10, 7, "#ffffff", 1, 1);
        px(ctx, 7, 10, "#1a1c22", 3, 1);
    };
}

function pintorBrujo(ribete, orbe) {
    return (ctx) => {
        px(ctx, 0, 0, FONDO_SUELO, 16, 16);
        // túnica
        px(ctx, 3, 6, "#5b3a8a", 10, 6);
        px(ctx, 2, 12, "#5b3a8a", 12, 2);
        px(ctx, 3, 14, "#4a2f73", 10, 1);
        // capucha con la cara en sombra
        px(ctx, 3, 1, "#6d46a8", 10, 6);
        px(ctx, 5, 3, "#241a33", 6, 3);
        px(ctx, 6, 4, orbe, 1, 1);
        px(ctx, 9, 4, orbe, 1, 1);
        // ribete y broche del nivel
        px(ctx, 3, 10, ribete, 10, 1);
        px(ctx, 4, 7, ribete, 2, 2);
        // bastón con orbe
        px(ctx, 13, 2, "#6b4a2a", 1, 12);
        px(ctx, 12, 1, orbe, 3, 3);
        px(ctx, 13, 2, "#ffffff", 1, 1);
    };
}


// ---------- Sprites por tipo ----------

const pintores = {
    SUELO(ctx) {
        // baldosa gris con borde hundido y dos motitas
        px(ctx, 0, 0, "#4a4e5a", 16, 16);
        px(ctx, 0, 15, "#3f4350", 16, 1);
        px(ctx, 15, 0, "#3f4350", 1, 16);
        px(ctx, 4, 4, "#565b68");
        px(ctx, 11, 9, "#565b68");
    },

    MURO(ctx) {
        // tabique de ladrillo oscuro
        px(ctx, 0, 0, "#151720", 16, 16);
        for (const y of [0, 5, 10, 15]) px(ctx, 0, y, "#2a2e3a", 16, 1);
        for (const x of [8]) px(ctx, x, 1, "#2a2e3a", 1, 4);
        for (const x of [3, 12]) px(ctx, x, 6, "#2a2e3a", 1, 4);
        for (const x of [8]) px(ctx, x, 11, "#2a2e3a", 1, 4);
        px(ctx, 2, 2, "#1e2230"); // sombrita para dar textura
        px(ctx, 13, 7, "#1e2230");
    },

    PUERTA(ctx) {
        // puerta de madera con marco y pomo dorado
        px(ctx, 0, 0, "#6f4a24", 16, 16);          // marco
        px(ctx, 2, 2, "#a8743a", 12, 12);          // madera
        for (const x of [2, 7, 12]) px(ctx, x, 2, "#4a3018", 1, 12);  // tablones
        px(ctx, 11, 7, "#c9a227", 2, 2);           // pomo
        px(ctx, 2, 13, "#5a3a1a", 12, 1);          // zócalo
        px(ctx, 0, 0, "#151720", 16, 1);
        px(ctx, 0, 15, "#151720", 16, 1);
    },

    COFRE(ctx) {
        // cofre de madera con cerradura dorada
        px(ctx, 0, 0, "#5a3a14", 16, 16);          // contorno
        px(ctx, 1, 1, "#8a5a22", 14, 13);          // madera
        px(ctx, 1, 1, "#96652a", 14, 6);           // tapa más clara
        px(ctx, 1, 6, "#5a3a14", 14, 1);           // corte de la tapa
        px(ctx, 7, 5, "#c9a227", 2, 3);            // cerradura
        px(ctx, 7, 5, "#efe0a0", 2, 1);            // brillo
        px(ctx, 1, 14, "#5a3a14", 14, 1);          // base
        px(ctx, 3, 3, "#a3762f");                  // veta
        px(ctx, 9, 4, "#a3762f");
    },

    TRAMPA(ctx) {
        // placa metálica con pinchos
        px(ctx, 0, 0, "#3a3d46", 16, 16);
        px(ctx, 0, 0, "#26282f", 16, 1);
        px(ctx, 0, 15, "#26282f", 16, 1);
        for (const cx of [3, 8, 13]) {
            // pincho triangular: punta arriba
            px(ctx, cx, 3, "#c7cdd8");
            px(ctx, cx - 1, 6, "#c7cdd8", 3, 4);
            px(ctx, cx - 1, 6, "#e06060", 1, 1);   // puntita de sangre
            px(ctx, cx - 2, 10, "#565b68", 5, 1);  // base metálica
        }
    },

    ENTRADA(ctx) {
        // portal de entrada: arco verde con resplandor
        px(ctx, 0, 0, "#1c4d33", 16, 16);
        px(ctx, 2, 2, "#3aa06a", 12, 12);
        px(ctx, 4, 4, "#7ee0a8", 8, 8);            // resplandor interior
        px(ctx, 6, 6, "#c6f5da", 4, 4);            // núcleo
        for (const [x, y] of [[3, 3], [10, 6], [5, 11]]) px(ctx, x, y, "#3aa06a"); // chispas
    },

    SALIDA(ctx) {
        // portal de salida: arco violeta
        px(ctx, 0, 0, "#3f1f57", 16, 16);
        px(ctx, 2, 2, "#7a3aa0", 12, 12);
        px(ctx, 4, 4, "#c29af0", 8, 8);
        px(ctx, 6, 6, "#f2e2ff", 4, 4);
        for (const [x, y] of [[3, 3], [10, 6], [5, 11]]) px(ctx, x, y, "#7a3aa0");
    },

    ESCALERA(ctx) {
        // hueco con escalones que bajan hacia el fondo
        px(ctx, 0, 0, FONDO_SUELO, 16, 16);
        px(ctx, 4, 2, "#0c0d12", 9, 13);
        px(ctx, 4, 3, "#c7cdd8", 9, 2);
        px(ctx, 5, 6, "#aab4c0", 8, 2);
        px(ctx, 6, 9, "#8b95a3", 7, 2);
        px(ctx, 7, 12, "#6d7684", 6, 2);
        px(ctx, 3, 2, "#4a4e5a", 1, 13);
        px(ctx, 13, 2, "#4a4e5a", 1, 13);
    },

    // ---------- Jugador ----------
    JUGADOR(ctx) {
        // capa
        px(ctx, 3, 8, "#3a5a9a", 10, 5);
        // piernas y botas
        px(ctx, 4, 12, "#7d8694", 3, 3);
        px(ctx, 9, 12, "#7d8694", 3, 3);
        px(ctx, 4, 15, "#2a2e38", 3, 1);
        px(ctx, 9, 15, "#2a2e38", 3, 1);
        // torso y peto
        px(ctx, 4, 6, "#c7cdd8", 8, 6);
        px(ctx, 5, 7, "#e6ebf2", 6, 2);
        // cinturón
        px(ctx, 4, 10, "#c9a227", 8, 1);
        // brazos
        px(ctx, 2, 7, "#c7cdd8", 2, 4);
        px(ctx, 12, 7, "#c7cdd8", 2, 4);
        // cabeza, casco y penacho
        px(ctx, 5, 1, "#c7cdd8", 6, 4);
        px(ctx, 5, 3, "#2a2e38", 6, 1);
        px(ctx, 7, 0, "#c0392b", 2, 2);
        // escudo
        px(ctx, 0, 6, "#6b4a2a", 3, 4);
        px(ctx, 0, 6, "#c9a227", 3, 1);
        px(ctx, 1, 7, "#c9a227", 1, 2);
        // espada
        px(ctx, 13, 3, "#eef2f7", 1, 8);
        px(ctx, 12, 10, "#c9a227", 3, 1);
        px(ctx, 13, 11, "#6b4a2a", 1, 2);
    },

    // ---------- Enemigos: familia x nivel ----------
    ZOMBI: pintorZombi("#4f6b3e"),
    ZOMBIBRONCE: pintorZombi("#b87333"),
    ZOMBIPLATA: pintorZombi("#c0c7d0"),
    ZOMBIORO: pintorZombi("#c9a227"),

    GELATINA: pintorGelatina("#3fa796", "#7ee0c8"),
    GELATINABRONCE: pintorGelatina("#b87333", "#e0a86a"),
    GELATINAPLATA: pintorGelatina("#aab4c0", "#e9f0f7"),
    GELATINAORO: pintorGelatina("#c9a227", "#f2e2a0"),

    BRUJO: pintorBrujo("#8a5cc9", "#c08bff"),
    BRUJOBRONCE: pintorBrujo("#b87333", "#ffb066"),
    BRUJOPLATA: pintorBrujo("#cfd8e3", "#f2f7ff"),
    BRUJOORO: pintorBrujo("#c9a227", "#ffe066"),
};

// Baking: cada sprite se pinta una única vez
export const sprites = {};
for (const [tipo, pintar] of Object.entries(pintores)) {
    const c = canvas16();
    pintar(c.getContext("2d"));
    sprites[tipo] = c;
}

// Pinta el sprite de un tipo en el lienzo principal, ajustado al tamaño de celda.
export function sellarSprite(ctx, tipo, x, y, tamCelda) {
    const sprite = sprites[tipo];
    if (!sprite) return;
    ctx.imageSmoothingEnabled = false;
    ctx.drawImage(sprite, x * tamCelda, y * tamCelda, tamCelda, tamCelda);
}
