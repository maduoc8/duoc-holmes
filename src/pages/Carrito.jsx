import { useEffect, useState } from "react";
import { Row, Col, Card, ListGroup, Image, Button, Form, InputGroup, Alert } from "react-bootstrap";
import { Link } from "react-router";
import EstadoCarga from "../components/EstadoCarga";
import ErroresApi from "../components/ErroresApi";
import { crearPedido, listarLibros, obtenerTienda, urlImagen } from "../api";
import { formatoPesos } from "../formato";

function Carrito({ carrito, sesion, cambiarCantidad, eliminarDelCarrito, vaciarCarrito }) {
    const [libros, setLibros] = useState(null);
    const [tienda, setTienda] = useState(null);
    const [error, setError] = useState("");
    const [pagando, setPagando] = useState(false);
    const [errorPago, setErrorPago] = useState(null);
    const [pedido, setPedido] = useState(null);

    useEffect(() => {
        listarLibros(true).then(setLibros).catch(e => setError(e.message));
        obtenerTienda().then(setTienda).catch(e => setError(e.message));
    }, []);

    if (pedido) {
        return (
            <main>
                <Alert variant="success">
                    <Alert.Heading as="h1" className="fs-4">¡Gracias por tu compra, {pedido.usuario.nombre}!</Alert.Heading>
                    <p className="mb-0">
                        Tu pedido <strong>N° {pedido.id}</strong> quedó registrado.
                        Total pagado: <strong>{formatoPesos(pedido.total)}</strong>.
                    </p>
                </Alert>

                <ListGroup className="mb-3">
                    {pedido.detalles.map(detalle => (
                        <ListGroup.Item key={detalle.id} className="d-flex justify-content-between">
                            <span>{detalle.libro.titulo} × {detalle.cantidad}</span>
                            <span>{formatoPesos(detalle.subtotal)}</span>
                        </ListGroup.Item>
                    ))}
                    <ListGroup.Item className="d-flex justify-content-between">
                        <span>Despacho</span>
                        <span>{formatoPesos(pedido.despacho)}</span>
                    </ListGroup.Item>
                </ListGroup>

                <Button as={Link} to="/libros" variant="warning">Seguir comprando</Button>
            </main>
        );
    }

    if (!libros || !tienda || error) return <EstadoCarga error={error} />;

    const lineas = carrito
        .map(item => ({ ...item, libro: libros.find(l => l.id === item.id) }))
        .filter(item => item.libro);

    let subtotal = 0;
    for (const item of lineas) {
        subtotal += item.libro.precio * item.cantidad;
    }
    const despacho = subtotal > 0 ? tienda.costoDespacho : 0;

    async function pagar() {
        setPagando(true);
        setErrorPago(null);
        try {
            const creado = await crearPedido({
                usuarioId: sesion.id,
                items: lineas.map(item => ({ libroId: item.id, cantidad: item.cantidad }))
            });
            vaciarCarrito();
            setPedido(creado);
        } catch (err) {
            setErrorPago(err);
            listarLibros(true).then(setLibros).catch(() => {});
        } finally {
            setPagando(false);
        }
    }

    return (
        <main>
            <h1 className="mb-4">Mi carrito de compras</h1>

            <Row className="g-4">
                <Col as="section" lg={8}>
                    {lineas.length === 0 && <p className="text-muted">Tu carrito está vacío.</p>}
                    <ListGroup className="mb-3">
                        {lineas.map(item => {
                            const libro = item.libro;

                            return (
                                <ListGroup.Item key={item.id} as="article" className="py-3">
                                    <Row className="align-items-center g-3">
                                        <Col xs={3} md={2}>
                                            <Image src={urlImagen(libro)} alt={libro.alt} rounded height="72" className="w-100 object-fit-contain bg-body-tertiary" />
                                        </Col>

                                        <Col xs={9} md={4}>
                                            <h3 className="fs-6 mb-1">
                                                <Link to={`/libros/${libro.id}`} className="link-dark">{libro.titulo}</Link>
                                            </h3>
                                            <small className="text-muted">{libro.autor} · {libro.formato} · Código {libro.codigo}</small>
                                        </Col>

                                        <Col xs={4} md={2} className="fw-bold">{formatoPesos(libro.precio)}</Col>

                                        <Col xs={5} md={2}>
                                            <InputGroup size="sm">
                                                <Button variant="outline-secondary" onClick={() => cambiarCantidad(libro, item.cantidad - 1)}>−</Button>
                                                <Form.Control
                                                    type="number"
                                                    value={item.cantidad}
                                                    min="1"
                                                    max={libro.stock}
                                                    className="text-center"
                                                    aria-label={`Cantidad de ${libro.titulo}`}
                                                    onChange={e => {
                                                        const nuevaCantidad = Number(e.target.value);
                                                        if (nuevaCantidad >= 1) cambiarCantidad(libro, nuevaCantidad);
                                                    }}
                                                />
                                                <Button variant="outline-secondary" onClick={() => cambiarCantidad(libro, item.cantidad + 1)}>+</Button>
                                            </InputGroup>
                                        </Col>

                                        <Col xs={3} md={2} className="text-end">
                                            <Button variant="outline-danger" size="sm" onClick={() => eliminarDelCarrito(item.id)}>Eliminar</Button>
                                        </Col>
                                    </Row>
                                </ListGroup.Item>
                            );
                        })}
                    </ListGroup>

                    <Link to="/libros" className="link-dark">Seguir comprando</Link>
                </Col>

                <Col as="aside" lg={4}>
                    <Card>
                        <Card.Body>
                            <Card.Title as="h2" className="fs-5 mb-3">Resumen</Card.Title>
                            <Row as="dl">
                                <Col as="dt" xs={6}>Subtotal</Col>
                                <Col as="dd" xs={6} className="text-end">{formatoPesos(subtotal)}</Col>
                                <Col as="dt" xs={6}>Despacho</Col>
                                <Col as="dd" xs={6} className="text-end">{formatoPesos(despacho)}</Col>
                                <Col as="dt" xs={6} className="border-top pt-2">TOTAL</Col>
                                <Col as="dd" xs={6} className="border-top pt-2 text-end fw-bold">{formatoPesos(subtotal + despacho)}</Col>
                            </Row>

                            <ErroresApi error={errorPago} />

                            {sesion ? (
                                <Button variant="warning" className="w-100" disabled={lineas.length === 0 || pagando} onClick={pagar}>
                                    {pagando ? "Procesando pago..." : "Pagar"}
                                </Button>
                            ) : (
                                <Button as={Link} to="/login" variant="warning" className="w-100">
                                    Inicia sesión para pagar
                                </Button>
                            )}

                            <p className="mt-3 mb-0 small text-muted">
                                Mientras eliges, el carrito se guarda en <code>localStorage</code> (se
                                conserva si cierras la pestaña). Al pagar, se envía al backend y queda
                                guardado como pedido en la base de datos.
                            </p>
                        </Card.Body>
                    </Card>
                </Col>
            </Row>
        </main>
    );
}

export default Carrito;
