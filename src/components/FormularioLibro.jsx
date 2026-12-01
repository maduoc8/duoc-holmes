import { useEffect, useState } from "react";
import { Row, Col, Card, Form, Button, Alert, Image } from "react-bootstrap";
import { Link, useNavigate } from "react-router";
import ErroresApi from "./ErroresApi";
import {
    actualizarLibro, crearLibro, eliminarLibro, listarAutores, listarCategorias, listarIdiomas, listarPaises,
    subirImagenLibro, eliminarImagenLibro, urlImagen
} from "../api";

const TIPOS_DE_IMAGEN = ["image/jpeg", "image/png", "image/webp", "image/gif"];
const MAXIMO_IMAGEN = 2 * 1024 * 1024;
const ANIO_ACTUAL = new Date().getFullYear();

function FormularioLibro({ libro, esNuevo }) {
    const navigate = useNavigate();
    const [categorias, setCategorias] = useState([]);
    const [paises, setPaises] = useState([]);
    const [idiomas, setIdiomas] = useState([]);
    const [autores, setAutores] = useState([]);
    const [codigo, setCodigo] = useState(libro.codigo);
    const [categoria, setCategoria] = useState(libro.categoria ? String(libro.categoria.id) : "");
    const [titulo, setTitulo] = useState(libro.titulo);
    const [autor, setAutor] = useState(libro.autor);
    const [editorial, setEditorial] = useState(libro.editorial);
    const [pais, setPais] = useState(libro.pais ? String(libro.pais.id) : "");
    const [idioma, setIdioma] = useState(libro.idioma ? String(libro.idioma.id) : "");
    const [anio, setAnio] = useState(String(libro.anioPublicacion ?? ""));
    const [formato, setFormato] = useState(libro.formato);
    const [descripcion, setDescripcion] = useState(libro.descripcion ?? "");
    const [precio, setPrecio] = useState(String(libro.precio));
    const [stock, setStock] = useState(String(libro.stock));
    const [stockCritico, setStockCritico] = useState(String(libro.stockCritico ?? ""));
    const [archivo, setArchivo] = useState(null);
    const [vistaPrevia, setVistaPrevia] = useState(null);
    const [quitarImagen, setQuitarImagen] = useState(false);
    const [idGuardado, setIdGuardado] = useState(esNuevo ? null : libro.id);
    const [destacado, setDestacado] = useState(libro.destacado);
    const [publicado, setPublicado] = useState(libro.publicado);
    const [enviado, setEnviado] = useState(false);
    const [enviando, setEnviando] = useState(false);
    const [error, setError] = useState(null);

    useEffect(() => {
        listarCategorias().then(setCategorias).catch(e => setError(e));
        listarPaises().then(setPaises).catch(e => setError(e));
        listarIdiomas().then(setIdiomas).catch(e => setError(e));
        listarAutores().then(setAutores).catch(e => setError(e));
    }, []);

    let errorCodigo = "";
    if (codigo.trim() === "") errorCodigo = "El código del libro es obligatorio.";
    else if (codigo.trim().length < 3) errorCodigo = "El código debe tener al menos 3 caracteres.";

    const errorCategoria = categoria === "" ? "Debe seleccionar una categoría." : "";
    const errorTitulo = titulo.trim() === "" ? "El título del libro es obligatorio." : "";
    const errorAutor = autor.trim() === "" ? "El autor es obligatorio." : "";
    const errorEditorial = editorial.trim() === "" ? "La editorial es obligatoria." : "";
    const errorPais = pais === "" ? "Debe seleccionar un país." : "";
    const errorIdioma = idioma === "" ? "Debe seleccionar un idioma." : "";
    const errorFormato = formato.trim() === "" ? "El formato es obligatorio." : "";

    let errorAnio = "";
    if (anio !== "" && (!Number.isInteger(Number(anio)) || Number(anio) < 1000 || Number(anio) > ANIO_ACTUAL)) {
        errorAnio = `El año de publicación debe ser un número entre 1000 y ${ANIO_ACTUAL}.`;
    }

    let errorPrecio = "";
    if (precio === "") errorPrecio = "El precio es obligatorio.";
    else if (Number(precio) < 0) errorPrecio = "El precio no puede ser negativo.";

    let errorStock = "";
    if (stock === "") errorStock = "El stock es obligatorio.";
    else if (!Number.isInteger(Number(stock)) || Number(stock) < 0) errorStock = "El stock debe ser un número entero mayor o igual a 0.";

    let errorCritico = "";
    if (stockCritico !== "" && (!Number.isInteger(Number(stockCritico)) || Number(stockCritico) < 0)) {
        errorCritico = "El stock crítico debe ser un número entero igual o mayor a 0.";
    }

    let errorArchivo = "";
    if (archivo && !TIPOS_DE_IMAGEN.includes(archivo.type)) errorArchivo = "La portada debe ser JPG, PNG, WEBP o GIF.";
    else if (archivo && archivo.size > MAXIMO_IMAGEN) errorArchivo = "La portada no puede superar los 2 MB.";

    const stockBajo = stock !== "" && stockCritico !== "" && Number(stock) <= Number(stockCritico);

    let imagenAMostrar = null;
    if (vistaPrevia) imagenAMostrar = vistaPrevia;
    else if (libro.imagen && !quitarImagen) imagenAMostrar = urlImagen(libro);

    function elegirArchivo(e) {
        const elegido = e.target.files[0] ?? null;
        if (vistaPrevia) URL.revokeObjectURL(vistaPrevia);
        setArchivo(elegido);
        setVistaPrevia(elegido ? URL.createObjectURL(elegido) : null);
        setQuitarImagen(false);
    }

    async function enviar(e) {
        e.preventDefault();
        setEnviado(true);
        setError(null);

        if (errorCodigo || errorCategoria || errorTitulo || errorAutor || errorEditorial || errorPais || errorIdioma
            || errorFormato || errorAnio || errorPrecio || errorStock || errorCritico || errorArchivo) {
            return;
        }

        const datos = {
            codigo: codigo.trim(),
            titulo: titulo.trim(),
            autor: autor.trim(),
            categoria: { id: Number(categoria) },
            pais: { id: Number(pais) },
            idioma: { id: Number(idioma) },
            editorial: editorial.trim(),
            anioPublicacion: anio === "" ? null : Number(anio),
            formato: formato.trim(),
            precio: Number(precio),
            stock: Number(stock),
            stockCritico: stockCritico === "" ? null : Number(stockCritico),
            alt: esNuevo ? null : libro.alt,
            descripcion: descripcion.trim() || null,
            destacado,
            publicado
        };

        setEnviando(true);
        try {
            const guardado = idGuardado ? await actualizarLibro(idGuardado, datos) : await crearLibro(datos);
            setIdGuardado(guardado.id);

            if (archivo) await subirImagenLibro(guardado.id, archivo);
            else if (quitarImagen) await eliminarImagenLibro(guardado.id);

            navigate(`/admin/libros/${guardado.id}`);
        } catch (err) {
            setError(err);
            setEnviando(false);
        }
    }

    async function eliminar() {
        if (!window.confirm(`¿Eliminar el libro ${libro.titulo}? Esta acción no se puede deshacer.`)) return;
        try {
            await eliminarLibro(libro.id);
            navigate("/admin/libros");
        } catch (err) {
            setError(err);
        }
    }

    return (
        <Card className="my-4 shadow-sm">
            <Card.Header as="h2" className="h6 bg-dark text-warning">
                {esNuevo ? "Datos del libro" : "Datos del libro " + libro.codigo}
            </Card.Header>

            <Card.Body>
                <Form noValidate onSubmit={enviar}>
                    <Row>
                        <Col md={6}>
                            <Form.Group className="mb-3" controlId="codigo">
                                <Form.Label>Código del libro</Form.Label>
                                <Form.Control
                                    type="text"
                                    placeholder="NCH-016"
                                    maxLength={20}
                                    value={codigo}
                                    onChange={e => setCodigo(e.target.value)}
                                    isInvalid={(enviado || codigo !== "") && errorCodigo !== ""}
                                />
                                <Form.Text>Mínimo 3 caracteres. Debe ser único.</Form.Text>
                                <Form.Control.Feedback type="invalid">{errorCodigo}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={6}>
                            <Form.Group className="mb-3" controlId="categoria">
                                <Form.Label>Categoría</Form.Label>
                                <Form.Select
                                    value={categoria}
                                    onChange={e => setCategoria(e.target.value)}
                                    isInvalid={enviado && errorCategoria !== ""}
                                >
                                    <option value="">-- Seleccione la categoría --</option>
                                    {categorias.map(c => (
                                        <option key={c.id} value={c.id}>{c.nombre}</option>
                                    ))}
                                </Form.Select>
                                <Form.Control.Feedback type="invalid">{errorCategoria}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row>
                        <Col md={8}>
                            <Form.Group className="mb-3" controlId="titulo">
                                <Form.Label>Título</Form.Label>
                                <Form.Control
                                    type="text"
                                    maxLength={150}
                                    value={titulo}
                                    onChange={e => setTitulo(e.target.value)}
                                    isInvalid={enviado && errorTitulo !== ""}
                                />
                                <Form.Control.Feedback type="invalid">{errorTitulo}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group className="mb-3" controlId="formato">
                                <Form.Label>Formato</Form.Label>
                                <Form.Control
                                    type="text"
                                    maxLength={40}
                                    placeholder="Tapa blanda, Tapa dura, Bolsillo..."
                                    value={formato}
                                    onChange={e => setFormato(e.target.value)}
                                    isInvalid={enviado && errorFormato !== ""}
                                />
                                <Form.Control.Feedback type="invalid">{errorFormato}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row>
                        <Col md={6}>
                            <Form.Group className="mb-3" controlId="autor">
                                <Form.Label>Autor</Form.Label>
                                <Form.Control
                                    type="text"
                                    maxLength={100}
                                    list="autores-registrados"
                                    value={autor}
                                    onChange={e => setAutor(e.target.value)}
                                    isInvalid={enviado && errorAutor !== ""}
                                />
                                <datalist id="autores-registrados">
                                    {autores.map(nombre => (
                                        <option key={nombre} value={nombre} />
                                    ))}
                                </datalist>
                                <Form.Text>Escribe el nombre completo. Se sugieren los autores ya registrados.</Form.Text>
                                <Form.Control.Feedback type="invalid">{errorAutor}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={6}>
                            <Form.Group className="mb-3" controlId="editorial">
                                <Form.Label>Editorial</Form.Label>
                                <Form.Control
                                    type="text"
                                    maxLength={100}
                                    value={editorial}
                                    onChange={e => setEditorial(e.target.value)}
                                    isInvalid={enviado && errorEditorial !== ""}
                                />
                                <Form.Control.Feedback type="invalid">{errorEditorial}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Row>
                        <Col md={4}>
                            <Form.Group className="mb-3" controlId="pais">
                                <Form.Label>País del autor</Form.Label>
                                <Form.Select value={pais} onChange={e => setPais(e.target.value)} isInvalid={enviado && errorPais !== ""}>
                                    <option value="">-- Seleccione el país --</option>
                                    {paises.map(p => (
                                        <option key={p.id} value={p.id}>{p.nombre}</option>
                                    ))}
                                </Form.Select>
                                <Form.Control.Feedback type="invalid">{errorPais}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group className="mb-3" controlId="idioma">
                                <Form.Label>Idioma de la edición</Form.Label>
                                <Form.Select value={idioma} onChange={e => setIdioma(e.target.value)} isInvalid={enviado && errorIdioma !== ""}>
                                    <option value="">-- Seleccione el idioma --</option>
                                    {idiomas.map(i => (
                                        <option key={i.id} value={i.id}>{i.nombre}</option>
                                    ))}
                                </Form.Select>
                                <Form.Control.Feedback type="invalid">{errorIdioma}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group className="mb-3" controlId="anio">
                                <Form.Label>Año de publicación (opcional)</Form.Label>
                                <Form.Control
                                    type="number"
                                    min="1000"
                                    max={ANIO_ACTUAL}
                                    step="1"
                                    value={anio}
                                    onChange={e => setAnio(e.target.value)}
                                    isInvalid={errorAnio !== ""}
                                />
                                <Form.Control.Feedback type="invalid">{errorAnio}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    <Form.Group className="mb-3" controlId="descripcion">
                        <Form.Label>Descripción (opcional)</Form.Label>
                        <Form.Control as="textarea" rows={5} maxLength={500} value={descripcion} onChange={e => setDescripcion(e.target.value)} />
                        <Form.Text>Máximo 500 caracteres. Quedan {500 - descripcion.length}.</Form.Text>
                    </Form.Group>

                    <Row>
                        <Col md={4}>
                            <Form.Group className="mb-3" controlId="precio">
                                <Form.Label>Precio</Form.Label>
                                <Form.Control
                                    type="number"
                                    min="0"
                                    step="0.01"
                                    value={precio}
                                    onChange={e => setPrecio(e.target.value)}
                                    isInvalid={(enviado || precio !== "") && errorPrecio !== ""}
                                />
                                <Form.Text>Mínimo 0. Un precio 0 se considera libro GRATIS. Admite decimales.</Form.Text>
                                <Form.Control.Feedback type="invalid">{errorPrecio}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group className="mb-3" controlId="stock">
                                <Form.Label>Stock</Form.Label>
                                <Form.Control
                                    type="number"
                                    min="0"
                                    step="1"
                                    value={stock}
                                    onChange={e => setStock(e.target.value)}
                                    isInvalid={(enviado || stock !== "") && errorStock !== ""}
                                />
                                <Form.Text>Cantidad en inventario. Sólo números enteros.</Form.Text>
                                <Form.Control.Feedback type="invalid">{errorStock}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                        <Col md={4}>
                            <Form.Group className="mb-3" controlId="stock-critico">
                                <Form.Label>Stock crítico (opcional)</Form.Label>
                                <Form.Control
                                    type="number"
                                    min="0"
                                    step="1"
                                    value={stockCritico}
                                    onChange={e => setStockCritico(e.target.value)}
                                    isInvalid={errorCritico !== ""}
                                />
                                <Form.Text>Se muestra una alerta cuando el stock sea igual o inferior a este valor.</Form.Text>
                                <Form.Control.Feedback type="invalid">{errorCritico}</Form.Control.Feedback>
                            </Form.Group>
                        </Col>
                    </Row>

                    {stockBajo && (
                        <Alert variant="warning">
                            Atención: el stock actual ({stock}) es igual o inferior al stock crítico configurado ({stockCritico}).
                        </Alert>
                    )}

                    <Form.Group className="mb-3" controlId="imagen">
                        <Form.Label>Portada (opcional)</Form.Label>
                        <Form.Control
                            type="file"
                            accept={TIPOS_DE_IMAGEN.join(",")}
                            onChange={elegirArchivo}
                            isInvalid={errorArchivo !== ""}
                        />
                        <Form.Text>JPG, PNG, WEBP o GIF de hasta 2 MB. Se guarda en la base de datos junto con el libro. Sin portada se muestra la imagen predeterminada.</Form.Text>
                        <Form.Control.Feedback type="invalid">{errorArchivo}</Form.Control.Feedback>
                    </Form.Group>

                    {imagenAMostrar && <Image src={imagenAMostrar} alt={titulo} width="150" height="225" rounded thumbnail className="mb-3 object-fit-contain" />}

                    {libro.imagen && !archivo && (
                        <Form.Check
                            type="checkbox"
                            id="quitar-imagen"
                            label="Quitar la portada actual"
                            className="mb-3"
                            checked={quitarImagen}
                            onChange={e => setQuitarImagen(e.target.checked)}
                        />
                    )}

                    <Form.Check
                        type="checkbox"
                        id="publicado"
                        label="Publicar en la tienda"
                        className="mb-2"
                        checked={publicado}
                        onChange={e => setPublicado(e.target.checked)}
                    />

                    <Form.Check
                        type="checkbox"
                        id="destacado"
                        label="Mostrar como destacado en el inicio"
                        className="mb-3"
                        checked={destacado}
                        onChange={e => setDestacado(e.target.checked)}
                    />

                    <ErroresApi error={error} />

                    <div className="d-flex flex-wrap gap-2">
                        <Button type="submit" variant="warning" disabled={enviando}>
                            {enviando ? "Guardando..." : esNuevo ? "Guardar libro" : "Guardar cambios"}
                        </Button>
                        <Button as={Link} to="/admin/libros" variant="outline-dark">Cancelar</Button>
                        {!esNuevo && <Button variant="outline-danger" onClick={eliminar}>Eliminar libro</Button>}
                    </div>
                </Form>
            </Card.Body>
        </Card>
    );
}

export default FormularioLibro;
