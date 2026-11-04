// Catálogo de objetos que puede contener un cofre. Es la "verdad" del front,
// pero los ids son los que viajan a la BD (varchar(64)[]) y los que el modo jugar
// deberá interpretar: cualquier efecto futuro se define aquí y solo aquí.
// Sin copyright: nombres/dibujos propios, nada sacado de un juego existente.

export const OBJETOS = [
    { id: "pocion_vida", icono: "🧪", nombre: "Poción de vida", vida: 20 },
    { id: "pocion_fuerza", icono: "💪", nombre: "Poción de fuerza", ataque: 2 },
    { id: "pocion_velocidad", icono: "⚡", nombre: "Poción de velocidad", velocidad: 1 },
    { id: "espada_corta", icono: "🗡️", nombre: "Espada corta", ataque: 3 },
    { id: "hacha_madera", icono: "🪓", nombre: "Hacha de madera", ataque: 4 },
    { id: "escudo_madera", icono: "🛡️", nombre: "Escudo de madera", defensa: 2 },
    { id: "escudo_hierro", icono: "🛡️", nombre: "Escudo de hierro", defensa: 4 },
    { id: "amuleto", icono: "📿", nombre: "Amuleto del peregrino", defensa: 1 },
    { id: "anillo", icono: "💍", nombre: "Anillo esmeralda", vida: 5 },
];

// Descripción del efecto generada en función de las propiedades de juego.
export function descripcion(o) {
    const partes = [];
    if (o.vida) partes.push(`+${o.vida} vida`);
    if (o.ataque) partes.push(`+${o.ataque} ataque`);
    if (o.defensa) partes.push(`+${o.defensa} defensa`);
    if (o.velocidad) partes.push(`+${o.velocidad} velocidad`);
    if (o.oro) partes.push(`+${o.oro} oro`);
    return partes.join(", ");
}

export function buscarObjeto(id) {
    return OBJETOS.find((o) => o.id === id);
}

export function formatearObjeto(id) {
    const o = buscarObjeto(id);
    return o ? `${o.icono} ${o.nombre} (${descripcion(o)})` : `${id} (desconocido)`;
}
