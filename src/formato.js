export function formatoPesos(numero) {
    return `$${Number(numero).toLocaleString("es-CL")}`;
}

export function formatoFecha(iso) {
    if (!iso) return "—";
    return new Date(iso.slice(0, 10) + "T00:00:00").toLocaleDateString("es-CL", { dateStyle: "long" });
}

export function formatoFechaHora(iso) {
    if (!iso) return "—";
    return new Date(iso).toLocaleString("es-CL", { dateStyle: "long", timeStyle: "short" });
}

export function enStockCritico(libro) {
    return libro.stockCritico !== null && libro.stock <= libro.stockCritico;
}

export function nombreTipo(tipos, codigo) {
    return tipos.find(tipo => tipo.codigo === codigo)?.nombre ?? codigo;
}

export const FILAS_POR_PAGINA = 10;

export function paginar(lista, pagina, porPagina = FILAS_POR_PAGINA) {
    const totalPaginas = Math.max(1, Math.ceil(lista.length / porPagina));
    const paginaActual = Math.min(Math.max(1, pagina), totalPaginas);
    const inicio = (paginaActual - 1) * porPagina;
    return { visibles: lista.slice(inicio, inicio + porPagina), paginaActual, totalPaginas };
}

export function contieneTexto(valor, texto) {
    return (valor ?? "").toString().toLowerCase().includes(texto);
}
