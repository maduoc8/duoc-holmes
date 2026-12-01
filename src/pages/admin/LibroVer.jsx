import { useEffect, useState } from "react";
import { Row, Col, Button, Breadcrumb, Image } from "react-bootstrap";
import { Link } from "react-router";
import EstadoCarga from "../../components/EstadoCarga";
import { obtenerLibro, urlImagen } from "../../api";
import { enStockCritico, formatoFechaHora, formatoPesos } from "../../formato";

function LibroVer({ id }) {
    const [libro, setLibro] = useState(null);
    const [error, setError] = useState("");

    useEffect(() => {
        obtenerLibro(id).then(setLibro).catch(e => setError(e.message));
    }, [id]);

    if (!libro || error) return <EstadoCarga error={error} />;

    const stockBajo = enStockCritico(libro);

    return (
        <>
            <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 border-bottom border-warning border-2 pb-2 mb-4">
                <h1 className="h3 m-0">{libro.titulo}</h1>
                <div className="d-flex flex-wrap gap-2">
                    <Button as={Link} to={`/admin/libros/${id}/editar`} variant="warning">Editar</Button>
                    <Button as={Link} to="/admin/libros" variant="outline-dark">Volver al listado</Button>
                </div>
            </div>

            <main>
                <Breadcrumb>
                    <Breadcrumb.Item linkAs={Link} linkProps={{ to: "/admin", className: "link-dark" }}>Dashboard</Breadcrumb.Item>
                    <Breadcrumb.Item linkAs={Link} linkProps={{ to: "/admin/libros", className: "link-dark" }}>Libros</Breadcrumb.Item>
                    <Breadcrumb.Item active>{libro.codigo}</Breadcrumb.Item>
                </Breadcrumb>

                <section className="mb-4">
                    <h2 className="h5">Ficha del libro</h2>
                    <Row as="dl">
                        <Col as="dt" sm={4} lg={3}>Código del libro</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.codigo}</Col>
                        <Col as="dt" sm={4} lg={3}>Título</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.titulo}</Col>
                        <Col as="dt" sm={4} lg={3}>Autor</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.autor}</Col>
                        <Col as="dt" sm={4} lg={3}>Editorial</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.editorial}</Col>
                        <Col as="dt" sm={4} lg={3}>Año de publicación</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.anioPublicacion ?? "Sin información"}</Col>
                        <Col as="dt" sm={4} lg={3}>País del autor</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.pais.nombre}</Col>
                        <Col as="dt" sm={4} lg={3}>Idioma de la edición</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.idioma.nombre}</Col>
                        <Col as="dt" sm={4} lg={3}>Categoría</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.categoria.nombre}</Col>
                        <Col as="dt" sm={4} lg={3}>Formato</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.formato}</Col>
                        <Col as="dt" sm={4} lg={3}>Precio</Col>
                        <Col as="dd" sm={8} lg={9}>{formatoPesos(libro.precio)}</Col>
                        <Col as="dt" sm={4} lg={3}>Stock</Col>
                        <Col as="dd" sm={8} lg={9} className={stockBajo ? "text-danger fw-bold" : ""}>
                            {libro.stock} unidades{stockBajo && " (bajo el stock crítico)"}
                        </Col>
                        <Col as="dt" sm={4} lg={3}>Stock crítico</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.stockCritico === null ? "Sin configurar" : `${libro.stockCritico} unidades`}</Col>
                        <Col as="dt" sm={4} lg={3}>Estado</Col>
                        <Col as="dd" sm={8} lg={9}>
                            {libro.publicado ? "Publicado en la tienda" : "Borrador (no visible en la tienda)"}
                            {libro.destacado && " · Destacado en el inicio"}
                        </Col>
                        <Col as="dt" sm={4} lg={3}>Descripción</Col>
                        <Col as="dd" sm={8} lg={9}>{libro.descripcion}</Col>
                        <Col as="dt" sm={4} lg={3}>Portada</Col>
                        <Col as="dd" sm={8} lg={9}>
                            <Image src={urlImagen(libro)} alt={libro.alt} width="200" height="300" rounded thumbnail className="object-fit-contain" />
                            {!libro.imagen && <p className="small text-muted mt-1 mb-0">Sin portada cargada: se muestra la imagen predeterminada.</p>}
                        </Col>
                        <Col as="dt" sm={4} lg={3}>Última modificación</Col>
                        <Col as="dd" sm={8} lg={9}>{formatoFechaHora(libro.fechaModificacion)}</Col>
                    </Row>
                </section>

                <section>
                    <h2 className="h5">Vista pública</h2>
                    <p>
                        Así ve el cliente este libro: <Link to={`/libros/${libro.id}`} className="link-dark">abrir el detalle en la tienda</Link>.
                    </p>
                </section>
            </main>
        </>
    );
}

export default LibroVer;
