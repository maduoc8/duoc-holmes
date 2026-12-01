import { useEffect, useState } from "react";
import { Row, Col, Breadcrumb, Image, Form, Button, Badge } from "react-bootstrap";
import { Link } from "react-router";
import TarjetaLibro from "../components/TarjetaLibro";
import EstadoCarga from "../components/EstadoCarga";
import { listarLibros, obtenerLibro, urlImagen } from "../api";
import { formatoPesos } from "../formato";

function DetalleLibro({ id, agregarAlCarrito }) {
    const [cantidad, setCantidad] = useState(1);
    const [libro, setLibro] = useState(null);
    const [libros, setLibros] = useState([]);
    const [error, setError] = useState("");

    useEffect(() => {
        obtenerLibro(id).then(setLibro).catch(e => setError(e.message));
        listarLibros(true).then(setLibros).catch(e => setError(e.message));
    }, [id]);

    if (!libro || error) return <EstadoCarga error={error} />;

    const relacionados = libros.filter(l => l.categoria.id === libro.categoria.id && l.id !== libro.id).slice(0, 4);

    const opciones = [];
    for (let i = 1; i <= Math.min(libro.stock, 5); i++) {
        opciones.push(i);
    }

    function enviar(e) {
        e.preventDefault();
        agregarAlCarrito(libro, cantidad);
    }

    return (
        <main>
            <Breadcrumb>
                <Breadcrumb.Item linkAs={Link} linkProps={{ to: "/", className: "link-dark" }}>Home</Breadcrumb.Item>
                <Breadcrumb.Item linkAs={Link} linkProps={{ to: `/libros?categoria=${libro.categoria.codigo}`, className: "link-dark" }}>
                    {libro.categoria.nombre}
                </Breadcrumb.Item>
                <Breadcrumb.Item active>{libro.titulo}</Breadcrumb.Item>
            </Breadcrumb>

            <Row as="article" className="g-4 mb-5">
                <Col md={5}>
                    <Image src={urlImagen(libro)} alt={libro.alt} rounded height="420" className="w-100 object-fit-contain bg-body-tertiary border p-3" />
                </Col>

                <Col md={7}>
                    <h1>{libro.titulo}</h1>
                    <p className="fs-5 mb-2">
                        de <Link to={`/libros?autor=${encodeURIComponent(libro.autor)}`} className="link-dark">{libro.autor}</Link>
                    </p>
                    <p className="fs-5 fw-bold">
                        {libro.precio === 0 ? "$0 (GRATIS)" : formatoPesos(libro.precio)}
                        <small className="text-muted fw-normal"> · {libro.formato}</small>
                    </p>

                    <Row as="dl">
                        <Col as="dt" sm={4}>Código</Col>
                        <Col as="dd" sm={8}>{libro.codigo}</Col>
                        <Col as="dt" sm={4}>Editorial</Col>
                        <Col as="dd" sm={8}>{libro.editorial}</Col>
                        <Col as="dt" sm={4}>Año de publicación</Col>
                        <Col as="dd" sm={8}>{libro.anioPublicacion ?? "—"}</Col>
                        <Col as="dt" sm={4}>País del autor</Col>
                        <Col as="dd" sm={8}>
                            <Link to={`/libros?pais=${libro.pais.id}`} className="link-dark">{libro.pais.nombre}</Link>
                        </Col>
                        <Col as="dt" sm={4}>Idioma</Col>
                        <Col as="dd" sm={8}>
                            <Link to={`/libros?idioma=${libro.idioma.id}`} className="link-dark">{libro.idioma.nombre}</Link>
                        </Col>
                        <Col as="dt" sm={4}>Categoría</Col>
                        <Col as="dd" sm={8}>{libro.categoria.nombre}</Col>
                        <Col as="dt" sm={4}>Disponibilidad</Col>
                        <Col as="dd" sm={8}>
                            {libro.stock > 0
                                ? <Badge bg="warning" text="dark">En stock ({libro.stock} unidades)</Badge>
                                : <Badge bg="secondary">Sin stock</Badge>}
                        </Col>
                    </Row>

                    <h2 className="fs-5">Descripción</h2>
                    <p>{libro.descripcion}</p>

                    <Form onSubmit={enviar}>
                        <Form.Group className="mb-3" controlId="cantidad">
                            <Form.Label>Cantidad</Form.Label>
                            <Form.Select value={cantidad} onChange={e => setCantidad(Number(e.target.value))}>
                                {opciones.map(numero => (
                                    <option key={numero} value={numero}>{numero}</option>
                                ))}
                            </Form.Select>
                        </Form.Group>
                        <Button type="submit" variant="warning" className="w-100">Añadir al carrito</Button>
                    </Form>

                    <p className="mt-3"><Link to="/carrito" className="link-dark">Ir al carrito de compras</Link></p>
                </Col>
            </Row>

            <section>
                <h2 className="mb-3">Libros relacionados</h2>
                <Row xs={1} sm={2} lg={4} className="g-4">
                    {relacionados.map(item => (
                        <Col key={item.id}>
                            <TarjetaLibro libro={item} />
                        </Col>
                    ))}
                </Row>
            </section>
        </main>
    );
}

export default DetalleLibro;
