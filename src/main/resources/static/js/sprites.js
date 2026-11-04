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
