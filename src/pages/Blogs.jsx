import { useEffect, useState } from "react";
import { Card, Row, Col, Button } from "react-bootstrap";
import { Link } from "react-router";
import EstadoCarga from "../components/EstadoCarga";
import { listarBlogs, urlImagen } from "../api";
import { formatoFecha } from "../formato";

function Blogs() {
    const [blogs, setBlogs] = useState(null);
    const [error, setError] = useState("");

    useEffect(() => {
        listarBlogs().then(setBlogs).catch(e => setError(e.message));
    }, []);

    return (
        <main>
            <h1 className="text-center">Noticias importantes</h1>
            <p className="text-center text-muted mb-4">Datos curiosos y novedades del mundo de los libros.</p>

            {(!blogs || error) && <EstadoCarga error={error} />}
            {blogs && blogs.length === 0 && <p className="text-center text-muted">Todavía no hay publicaciones.</p>}

            {blogs?.map(blog => (
                <Card as="article" key={blog.id} className="mb-4 shadow-sm">
                    <Row className="g-0">
                        <Col md={8}>
                            <Card.Body>
                                <Card.Title as="h2">{blog.titulo}</Card.Title>
                                <Card.Text>{blog.resumen}</Card.Text>
                                <Button as={Link} to={`/blogs/${blog.id}`} variant="warning">Ver caso</Button>
                                <Card.Text className="mt-3">
                                    <small className="text-muted">{formatoFecha(blog.fechaPublicacion)} · {blog.tema}</small>
                                </Card.Text>
                            </Card.Body>
                        </Col>
                        <Col md={4}>
                            <Card.Img
                                src={urlImagen(blog.libro)}
                                alt={blog.libro ? blog.libro.alt : blog.titulo}
                                height="280"
                                className="object-fit-contain bg-body-tertiary p-3"
                            />
                        </Col>
                    </Row>
                </Card>
            ))}
        </main>
    );
}

export default Blogs;
