import { useEffect, useState } from "react";
import { Row, Col, Card, ListGroup, Form, Button, InputGroup } from "react-bootstrap";
import { useSearchParams } from "react-router";
import TarjetaLibro from "../components/TarjetaLibro";
import EstadoCarga from "../components/EstadoCarga";
import Paginacion from "../components/Paginacion";
import { buscarLibros, listarAutores, listarCategorias, listarIdiomas, listarPaises } from "../api";
import { paginar } from "../formato";

const LIBROS_POR_PAGINA = 12;

function Libros({ agregarAlCarrito }) {
    const [parametros, setParametros] = useSearchParams();
    const [libros, setLibros] = useState(null);
    const [categorias, setCategorias] = useState([]);
    const [paises, setPaises] = useState([]);
    const [idiomas, setIdiomas] = useState([]);
    const [autores, setAutores] = useState([]);
    const [error, setError] = useState("");

    const categoria = parametros.get("categoria") ?? "";
    const pais = parametros.get("pais") ?? "";
    const idioma = parametros.get("idioma") ?? "";
    const autor = parametros.get("autor") ?? "";
    const texto = parametros.get("q") ?? "";
    const orden = parametros.get("orden") ?? "relevancia";
    const pagina = Number(parametros.get("pagina")) || 1;

    useEffect(() => {
        listarCategorias().then(setCategorias).catch(e => setError(e.message));
        listarPaises().then(setPaises).catch(e => setError(e.message));
        listarIdiomas().then(setIdiomas).catch(e => setError(e.message));
        listarAutores(true).then(setAutores).catch(e => setError(e.message));
    }, []);

    useEffect(() => {
        buscarLibros({ categoria, pais, idioma, autor, q: texto })
            .then(setLibros)
            .catch(e => setError(e.message));
    }, [categoria, pais, idioma, autor, texto]);

    function cambiarFiltro(clave, valor) {
        const nuevos = new URLSearchParams(parametros);
        if (valor) nuevos.set(clave, valor);
        else nuevos.delete(clave);
        nuevos.delete("pagina");
        setParametros(nuevos);
    }

    function buscar(e) {
        e.preventDefault();
        cambiarFiltro("q", new FormData(e.currentTarget).get("q").trim());
    }

    function cambiarPagina(numero) {
        const nuevos = new URLSearchParams(parametros);
        nuevos.set("pagina", numero);
        setParametros(nuevos);
        window.scrollTo(0, 0);
    }

    const listaLibros = [...(libros ?? [])];
    if (orden === "precio-asc") listaLibros.sort((a, b) => a.precio - b.precio);
    if (orden === "precio-desc") listaLibros.sort((a, b) => b.precio - a.precio);
    if (orden === "titulo") listaLibros.sort((a, b) => a.titulo.localeCompare(b.titulo, "es"));
    if (orden === "autor") listaLibros.sort((a, b) => a.autor.localeCompare(b.autor, "es"));

    const { visibles, paginaActual, totalPaginas } = paginar(listaLibros, pagina, LIBROS_POR_PAGINA);
    const hayFiltros = categoria !== "" || pais !== "" || idioma !== "" || autor !== "" || texto !== "";
    const categoriaActual = categorias.find(c => c.codigo === categoria);

    return (
        <Row className="g-4">
            <Col as="aside" md={3}>
                <Card className="mb-3">
                    <Card.Header as="h2" className="fs-6 bg-dark text-warning">Categorías</Card.Header>
                    <ListGroup variant="flush">
                        <ListGroup.Item action onClick={() => cambiarFiltro("categoria", "")} className={categoria === "" ? "fw-bold" : ""}>
                            Todas
                        </ListGroup.Item>
                        {categorias.map(c => (
                            <ListGroup.Item key={c.id} action onClick={() => cambiarFiltro("categoria", c.codigo)} className={categoria === c.codigo ? "fw-bold" : ""}>
                                {c.nombre}
                            </ListGroup.Item>
                        ))}
                    </ListGroup>
                </Card>

                <Card body className="mb-3">
                    <h2 className="fs-6">Buscar</h2>
                    <Form onSubmit={buscar} key={texto}>
                        <InputGroup size="sm">
                            <Form.Control
                                type="search"
                                name="q"
                                placeholder="Ej: Neruda"
                                aria-label="Buscar libros"
                                maxLength={100}
                                defaultValue={texto}
                            />
                            <Button type="submit" variant="warning">Buscar</Button>
                        </InputGroup>
                        <Form.Text>Busca en el título, el autor y la editorial.</Form.Text>
                    </Form>
                </Card>

                <Card body className="mb-3">
                    <h2 className="fs-6">Filtrar por</h2>
                    <Form.Group className="mb-2" controlId="filtro-autor">
                        <Form.Label className="small">Autor</Form.Label>
                        <Form.Select size="sm" value={autor} onChange={e => cambiarFiltro("autor", e.target.value)}>
                            <option value="">Todos</option>
                            {autores.map(nombre => (
                                <option key={nombre} value={nombre}>{nombre}</option>
                            ))}
                        </Form.Select>
                    </Form.Group>
                    <Form.Group className="mb-2" controlId="filtro-pais">
                        <Form.Label className="small">País del autor</Form.Label>
                        <Form.Select size="sm" value={pais} onChange={e => cambiarFiltro("pais", e.target.value)}>
                            <option value="">Todos</option>
                            {paises.map(p => (
                                <option key={p.id} value={p.id}>{p.nombre}</option>
                            ))}
                        </Form.Select>
                    </Form.Group>
                    <Form.Group className="mb-3" controlId="filtro-idioma">
                        <Form.Label className="small">Idioma</Form.Label>
                        <Form.Select size="sm" value={idioma} onChange={e => cambiarFiltro("idioma", e.target.value)}>
                            <option value="">Todos</option>
                            {idiomas.map(i => (
                                <option key={i.id} value={i.id}>{i.nombre}</option>
                            ))}
                        </Form.Select>
                    </Form.Group>
                    <Button variant="outline-dark" size="sm" disabled={!hayFiltros} onClick={() => setParametros({})}>
                        Limpiar filtros
                    </Button>
                </Card>

                <Card body>
                    <h2 className="fs-6">Ordenar por</h2>
                    <Form.Group controlId="orden">
                        <Form.Label className="small">Criterio</Form.Label>
                        <Form.Select value={orden} onChange={e => cambiarFiltro("orden", e.target.value === "relevancia" ? "" : e.target.value)}>
                            <option value="relevancia">Relevancia</option>
                            <option value="precio-asc">Menor precio</option>
                            <option value="precio-desc">Mayor precio</option>
                            <option value="titulo">Título (A-Z)</option>
                            <option value="autor">Autor (A-Z)</option>
                        </Form.Select>
                    </Form.Group>
                </Card>
            </Col>

            <Col as="main" md={9}>
                <h1>{categoriaActual ? categoriaActual.nombre : "Libros"}</h1>
                <p className="text-muted">Catálogo completo de la librería. Haz clic en un libro para ver su detalle.</p>
                {(!libros || error) && <EstadoCarga error={error} />}
                {libros && !error && (
                    <p className="small">
                        {listaLibros.length === 0
                            ? "No hay libros que coincidan con la búsqueda."
                            : `${listaLibros.length} ${listaLibros.length === 1 ? "libro encontrado" : "libros encontrados"}`}
                    </p>
                )}
                <Row xs={1} sm={2} lg={3} className="g-4">
                    {visibles.map(libro => (
                        <Col key={libro.id}>
                            <TarjetaLibro libro={libro} agregarAlCarrito={agregarAlCarrito} />
                        </Col>
                    ))}
                </Row>
                <Paginacion pagina={paginaActual} totalPaginas={totalPaginas} onCambiar={cambiarPagina} />
            </Col>
        </Row>
    );
}

export default Libros;
