import { useEffect, useState } from "react";
import { Breadcrumb, Image } from "react-bootstrap";
import { Link } from "react-router";
import EstadoCarga from "../components/EstadoCarga";
import { listarBlogs, obtenerBlog, urlImagen } from "../api";
import { formatoFecha } from "../formato";

function agruparBloques(bloques) {
    const grupos = [];
    for (const bloque of bloques) {
        const ultimo = grupos[grupos.length - 1];
        if (bloque.tipo === "item" && ultimo?.tipo === "lista") {
            ultimo.items.push(bloque.texto);
        } else if (bloque.tipo === "item") {
            grupos.push({ tipo: "lista", items: [bloque.texto] });
        } else {
            grupos.push(bloque);
        }
    }
    return grupos;
}

function DetalleBlog({ id }) {
    const [blog, setBlog] = useState(null);
    const [blogs, setBlogs] = useState([]);
    const [error, setError] = useState("");

    useEffect(() => {
        obtenerBlog(id).then(setBlog).catch(e => setError(e.message));
        listarBlogs().then(setBlogs).catch(() => setBlogs([]));
    }, [id]);

    if (!blog || error) return <EstadoCarga error={error} />;

    const grupos = agruparBloques(blog.bloques);
    const otros = blogs.filter(b => b.id !== blog.id);

    return (
        <main>
            <Breadcrumb>
                <Breadcrumb.Item linkAs={Link} linkProps={{ to: "/", className: "link-dark" }}>Home</Breadcrumb.Item>
                <Breadcrumb.Item linkAs={Link} linkProps={{ to: "/blogs", className: "link-dark" }}>Blogs</Breadcrumb.Item>
                <Breadcrumb.Item active>{blog.titulo}</Breadcrumb.Item>
            </Breadcrumb>

            <article>
                <h1>{blog.titulo}</h1>
                <p className="text-muted">
                    <small>
                        Publicado el {formatoFecha(blog.fechaPublicacion)} · Categoría: {blog.tema} · {blog.minutosLectura} minutos de lectura
                    </small>
                </p>

                <Image
                    src={urlImagen(blog.libro)}
                    alt={blog.libro ? blog.libro.alt : blog.titulo}
                    rounded
                    height="320"
                    className="w-100 object-fit-contain bg-body-tertiary p-3 mb-4"
                />

                {grupos.map((grupo, indice) => {
                    if (grupo.tipo === "subtitulo") return <h2 key={indice}>{grupo.texto}</h2>;
                    if (grupo.tipo === "lista") {
                        return (
                            <ul key={indice}>
                                {grupo.items.map((item, posicion) => (
                                    <li key={posicion}>{item}</li>
                                ))}
                            </ul>
                        );
                    }
                    return <p key={indice}>{grupo.texto}</p>;
                })}

                {blog.libro?.publicado && (
                    <p>
                        ¿Quieres leerlo? <Link to={`/libros/${blog.libro.id}`} className="link-dark fw-semibold">{blog.libro.titulo}</Link>,
                        de {blog.libro.autor}, está disponible en nuestra tienda.
                    </p>
                )}

                <p>
                    <Link to="/blogs" className="link-dark">Volver a los blogs</Link>
                    {otros.map(otro => (
                        <span key={otro.id}>
                            {" · "}
                            <Link to={`/blogs/${otro.id}`} className="link-dark">Leer {otro.titulo.split(":")[0]}</Link>
                        </span>
                    ))}
                </p>
            </article>
        </main>
    );
}

export default DetalleBlog;
