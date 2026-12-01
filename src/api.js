const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

export const PORTADA_PREDETERMINADA = "/img/libros/sin-portada.svg";

export class ApiError extends Error {
    constructor(mensaje, status, errores = null) {
        super(mensaje);
        this.name = "ApiError";
        this.status = status;
        this.errores = errores;
    }
}

async function pedir(ruta, opciones = {}) {
    let respuesta;
    try {
        respuesta = await fetch(`${API_URL}${ruta}`, opciones);
    } catch {
        throw new ApiError("No se pudo conectar con la API. Revisa que el backend esté corriendo.", 0);
    }

    if (respuesta.status === 204) return null;

    const datos = await respuesta.json().catch(() => null);
    if (!respuesta.ok) {
        throw new ApiError(datos?.mensaje ?? `Error ${respuesta.status}`, respuesta.status, datos?.errores ?? null);
    }
    return datos;
}

const enviarJson = (metodo, ruta, cuerpo) =>
    pedir(ruta, { method: metodo, headers: { "Content-Type": "application/json" }, body: JSON.stringify(cuerpo) });

function conParametros(ruta, parametros) {
    const consulta = new URLSearchParams();
    for (const [clave, valor] of Object.entries(parametros)) {
        if (valor !== undefined && valor !== null && valor !== "" && valor !== false) {
            consulta.set(clave, valor);
        }
    }
    const texto = consulta.toString();
    return texto ? `${ruta}?${texto}` : ruta;
}

export const obtenerTienda = () => pedir("/api/tienda");

export const listarCategorias = () => pedir("/api/categorias");
export const listarPaises = () => pedir("/api/paises");
export const listarIdiomas = () => pedir("/api/idiomas");
export const listarRegiones = () => pedir("/api/regiones");
export const listarComunas = (regionId) => pedir(`/api/regiones/${regionId}/comunas`);

export const listarLibros = (soloPublicados = false) =>
    pedir(soloPublicados ? "/api/libros?publicado=true" : "/api/libros");
export const buscarLibros = (filtros) => pedir(conParametros("/api/libros", { publicado: true, ...filtros }));
export const listarAutores = (soloPublicados = false) =>
    pedir(soloPublicados ? "/api/libros/autores?publicado=true" : "/api/libros/autores");
export const obtenerLibro = (id) => pedir(`/api/libros/${id}`);
export const crearLibro = (datos) => enviarJson("POST", "/api/libros", datos);
export const actualizarLibro = (id, datos) => enviarJson("PUT", `/api/libros/${id}`, datos);
export const eliminarLibro = (id) => pedir(`/api/libros/${id}`, { method: "DELETE" });

export const urlImagen = (libro) => (libro?.imagen ? `${API_URL}${libro.imagen}` : PORTADA_PREDETERMINADA);

export const subirImagenLibro = (id, archivo) => {
    const formulario = new FormData();
    formulario.append("archivo", archivo);
    return pedir(`/api/libros/${id}/imagen`, { method: "POST", body: formulario });
};

export const eliminarImagenLibro = (id) => pedir(`/api/libros/${id}/imagen`, { method: "DELETE" });

export const listarUsuarios = () => pedir("/api/usuarios");
export const obtenerUsuario = (id) => pedir(`/api/usuarios/${id}`);
export const crearUsuario = (datos) => enviarJson("POST", "/api/usuarios", datos);
export const actualizarUsuario = (id, datos) => enviarJson("PUT", `/api/usuarios/${id}`, datos);
export const eliminarUsuario = (id) => pedir(`/api/usuarios/${id}`, { method: "DELETE" });
export const listarTiposUsuario = () => pedir("/api/tipos-usuario");

export const iniciarSesion = (correo, contrasena) => enviarJson("POST", "/api/auth/login", { correo, contrasena });
export const registrarUsuario = (datos) => enviarJson("POST", "/api/auth/registro", datos);

export const listarMotivos = () => pedir("/api/mensajes/motivos");
export const enviarMensaje = (datos) => enviarJson("POST", "/api/mensajes", datos);

export const suscribirse = (correo) => enviarJson("POST", "/api/suscripciones", { correo });

export const listarBlogs = () => pedir("/api/blogs");
export const obtenerBlog = (id) => pedir(`/api/blogs/${id}`);

export const listarPedidos = (usuarioId) => pedir(usuarioId ? `/api/pedidos?usuarioId=${usuarioId}` : "/api/pedidos");
export const crearPedido = (datos) => enviarJson("POST", "/api/pedidos", datos);
