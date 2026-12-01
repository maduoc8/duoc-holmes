import { useEffect, useState } from "react";
import { Row, Col, Form, Button, Table, Badge, Alert } from "react-bootstrap";
import { Link } from "react-router";
import EstadoCarga from "../../components/EstadoCarga";
import Paginacion from "../../components/Paginacion";
import { eliminarLibro, listarCategorias, listarLibros } from "../../api";
import { contieneTexto, enStockCritico, formatoPesos, paginar } from "../../formato";

function AdminLibros() {
    const [libros, setLibros] = useState(null);
    const [categorias, setCategorias] = useState([]);
    const [error, setError] = useState("");
    const [aviso, setAviso] = useState(null);
    const [busqueda, setBusqueda] = useState("");
    const [categoria, setCategoria] = useState("");
    const [estado, setEstado] = useState("");
    const [pagina, setPagina] = useState(1);

    useEffect(() => {
        listarLibros().then(setLibros).catch(e => setError(e.message));
        listarCategorias().then(setCategorias).catch(e => setError(e.message));
    }, []);

    async function eliminar(libro) {
        if (!window.confirm(`¿Eliminar el libro ${libro.titulo}? Esta acción no se puede deshacer.`)) return;
        try {
            await eliminarLibro(libro.id);
            setLibros(actual => actual.filter(l => l.id !== libro.id));
            setAviso({ tipo: "success", texto: `Libro ${libro.codigo} eliminado.` });
        } catch (err) {
            setAviso({ tipo: "danger", texto: err.message });
        }
    }

    function cambiarFiltro(setFiltro) {
        return e => {
            setFiltro(e.target.value);
            setPagina(1);
        };
    }

    function limpiarFiltros() {
        setBusqueda("");
        setCategoria("");
        setEstado("");
        setPagina(1);
    }

    if (!libros || error) return <EstadoCarga error={error} />;

    const texto = busqueda.trim().toLowerCase();
    const filtrados = libros.filter(libro =>
        (texto === "" || contieneTexto(libro.codigo, texto) || contieneTexto(libro.titulo, texto) || contieneTexto(libro.autor, texto)) &&
        (categoria === "" || libro.categoria.codigo === categoria) &&
        (estado === "" ||
            (estado === "publicado" && libro.publicado) ||
            (estado === "borrador" && !libro.publicado) ||
            (estado === "critico" && enStockCritico(libro)))
    );
    const { visibles, paginaActual, totalPaginas } = paginar(filtrados, pagina);

    return (
        <>
            <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 border-bottom border-warning border-2 pb-2 mb-4">
                <h1 className="h3 m-0">Libros</h1>
                <Button as={Link} to="/admin/libros/nuevo" variant="warning">Nuevo libro</Button>
            </div>

            <main>
                <Form onSubmit={e => e.preventDefault()} className="mb-3">
                    <Row className="g-2 align-items-end">
                        <Col md={4}>
                            <Form.Group controlId="buscar">
                                <Form.Label>Buscar</Form.Label>
                                <Form.Control type="search" placeholder="Código, título o autor" maxLength={100} value={busqueda} onChange={cambiarFiltro(setBusqueda)} />
                            </Form.Group>
                        </Col>
                        <Col md={3}>
                            <Form.Group controlId="categoria">
                                <Form.Label>Categoría</Form.Label>
                                <Form.Select value={categoria} onChange={cambiarFiltro(setCategoria)}>
                                    <option value="">Todas</option>
                                    {categorias.map(c => (
                                        <option key={c.id} value={c.codigo}>{c.nombre}</option>
                                    ))}
                                </Form.Select>
                            </Form.Group>
                        </Col>
                        <Col md={3}>
                            <Form.Group controlId="estado">
                                <Form.Label>Estado</Form.Label>
                                <Form.Select value={estado} onChange={cambiarFiltro(setEstado)}>
                                    <option value="">Todos</option>
                                    <option value="publicado">Publicado</option>
                                    <option value="borrador">Borrador</option>
                                    <option value="critico">Stock crítico</option>
                                </Form.Select>
                            </Form.Group>
                        </Col>
                        <Col xs="auto">
                            <Button variant="outline-dark" onClick={limpiarFiltros}>Limpiar filtros</Button>
                        </Col>
                    </Row>
                </Form>

                {aviso && <Alert variant={aviso.tipo} dismissible onClose={() => setAviso(null)}>{aviso.texto}</Alert>}

                <Table striped bordered hover responsive size="sm" className="caption-top">
                    <caption>Listado de libros ({filtrados.length} de {libros.length} registros)</caption>
                    <thead>
                        <tr>
                            <th>Código</th>
                            <th>Título</th>
                            <th>Autor</th>
                            <th>Categoría</th>
                            <th>Precio</th>
                            <th>Stock</th>
                            <th>Stock crítico</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        {visibles.length === 0 && (
                            <tr>
                                <td colSpan={8} className="text-center text-muted">No hay libros que coincidan con los filtros.</td>
                            </tr>
                        )}
                        {visibles.map(libro => (
                            <tr key={libro.id}>
                                <th>{libro.codigo}</th>
                                <td>
                                    {libro.titulo}
                                    {!libro.publicado && <Badge bg="secondary" className="ms-2">Borrador</Badge>}
                                </td>
                                <td>{libro.autor}</td>
                                <td>{libro.categoria.nombre}</td>
                                <td>{formatoPesos(libro.precio)}</td>
                                <td>
                                    {enStockCritico(libro)
                                        ? <Badge bg="danger">{libro.stock}</Badge>
                                        : libro.stock}
                                </td>
                                <td>{libro.stockCritico ?? "—"}</td>
                                <td className="text-nowrap">
                                    <Link to={`/admin/libros/${libro.id}`} className="link-dark">Ver</Link>
                                    {" · "}
                                    <Link to={`/admin/libros/${libro.id}/editar`} className="link-dark">Editar</Link>
                                    {" · "}
                                    <Button variant="outline-danger" size="sm" onClick={() => eliminar(libro)}>Eliminar</Button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </Table>

                <Paginacion pagina={paginaActual} totalPaginas={totalPaginas} onCambiar={setPagina} />
            </main>
        </>
    );
}

export default AdminLibros;
