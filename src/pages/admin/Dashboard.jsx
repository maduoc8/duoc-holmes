import { useEffect, useState } from "react";
import { Row, Col, Card, Button, Table, Badge } from "react-bootstrap";
import { Link } from "react-router";
import EstadoCarga from "../../components/EstadoCarga";
import { listarLibros, listarPedidos, listarTiposUsuario, listarUsuarios } from "../../api";
import { enStockCritico, nombreTipo } from "../../formato";

function Dashboard({ sesion }) {
    const [libros, setLibros] = useState(null);
    const [usuarios, setUsuarios] = useState(null);
    const [pedidos, setPedidos] = useState(null);
    const [tipos, setTipos] = useState(null);
    const [error, setError] = useState("");

    useEffect(() => {
        listarLibros().then(setLibros).catch(e => setError(e.message));
        listarUsuarios().then(setUsuarios).catch(e => setError(e.message));
        listarPedidos().then(setPedidos).catch(e => setError(e.message));
        listarTiposUsuario().then(setTipos).catch(e => setError(e.message));
    }, []);

    if (!libros || !usuarios || !pedidos || !tipos || error) return <EstadoCarga error={error} />;

    const publicados = libros.filter(l => l.publicado);
    const criticos = libros.filter(enStockCritico);

    return (
        <>
            <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 border-bottom border-warning border-2 pb-2 mb-4">
                <h1 className="h3 m-0">¡Hola, {sesion.nombre}!</h1>
                <p className="m-0">Sesión iniciada como <strong>{sesion.correo}</strong> · Perfil: <strong>{nombreTipo(tipos, sesion.tipo)}</strong></p>
            </div>

            <main>
                <section className="mb-4">
                    <h2 className="h5">Resumen de hoy</h2>
                    <Row xs={1} md={2} lg={4} className="g-3">
                        <Col>
                            <Card body className="h-100 border-0 border-start border-warning border-4 shadow-sm"><strong className="d-block fs-3">{publicados.length}</strong> Libros publicados</Card>
                        </Col>
                        <Col>
                            <Card body className="h-100 border-0 border-start border-warning border-4 shadow-sm"><strong className="d-block fs-3">{criticos.length}</strong> Libros en stock crítico</Card>
                        </Col>
                        <Col>
                            <Card body className="h-100 border-0 border-start border-warning border-4 shadow-sm"><strong className="d-block fs-3">{usuarios.length}</strong> Usuarios registrados</Card>
                        </Col>
                        <Col>
                            <Card body className="h-100 border-0 border-start border-warning border-4 shadow-sm"><strong className="d-block fs-3">{pedidos.length}</strong> Pedidos registrados</Card>
                        </Col>
                    </Row>
                </section>

                <section className="mb-4">
                    <h2 className="h5">Mantenedores</h2>
                    <Row xs={1} md={2} className="g-3">
                        <Col>
                            <Card className="h-100">
                                <Card.Body>
                                    <Card.Title as="h3" className="h6">Libros</Card.Title>
                                    <Card.Text>Crear, editar, ver y eliminar los libros del catálogo.</Card.Text>
                                    <Button as={Link} to="/admin/libros" variant="outline-dark">Abrir mantenedor</Button>
                                </Card.Body>
                            </Card>
                        </Col>
                        <Col>
                            <Card className="h-100">
                                <Card.Body>
                                    <Card.Title as="h3" className="h6">Usuarios</Card.Title>
                                    <Card.Text>Administrar cuentas y perfiles ({tipos.map(t => t.nombre).join(", ")}).</Card.Text>
                                    <Button as={Link} to="/admin/usuarios" variant="outline-dark">Abrir mantenedor</Button>
                                </Card.Body>
                            </Card>
                        </Col>
                    </Row>
                </section>

                <section>
                    <h2 className="h5">Alertas de stock crítico</h2>
                    <p>
                        Se listan los libros cuyo stock actual es igual o inferior al stock
                        crítico configurado.
                    </p>

                    <Table striped bordered hover responsive size="sm" className="caption-top">
                        <caption>Libros que requieren reposición</caption>
                        <thead>
                            <tr>
                                <th>Código</th>
                                <th>Libro</th>
                                <th>Stock</th>
                                <th>Stock crítico</th>
                                <th>Acción</th>
                            </tr>
                        </thead>
                        <tbody>
                            {criticos.map(libro => (
                                <tr key={libro.id}>
                                    <th>{libro.codigo}</th>
                                    <td>{libro.titulo}</td>
                                    <td><Badge bg="danger">{libro.stock}</Badge></td>
                                    <td>{libro.stockCritico}</td>
                                    <td>
                                        <Link to={`/admin/libros/${libro.id}/editar`} className="link-dark">Editar</Link>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </Table>
                </section>
            </main>
        </>
    );
}

export default Dashboard;
