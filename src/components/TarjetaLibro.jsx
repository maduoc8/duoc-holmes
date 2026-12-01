import { Card, Button } from "react-bootstrap";
import { Link } from "react-router";
import { formatoPesos } from "../formato";
import { urlImagen } from "../api";

function TarjetaLibro({ libro, agregarAlCarrito }) {
    return (
        <Card className="h-100 shadow-sm">
            <Link to={`/libros/${libro.id}`}>
                <Card.Img variant="top" src={urlImagen(libro)} alt={libro.alt} height="240" className="object-fit-contain bg-body-tertiary p-2" />
            </Link>

            <Card.Body className="d-flex flex-column">
                <Card.Title className="fs-6 mb-1">
                    <Link to={`/libros/${libro.id}`} className="link-dark text-decoration-none">
                        {libro.titulo}
                    </Link>
                </Card.Title>
                <Card.Text className="small mb-1">{libro.autor}</Card.Text>
                <Card.Text className="small text-muted mb-1">
                    {libro.formato} · Categoría: {libro.categoria.nombre}
                </Card.Text>
                <Card.Text className="fw-bold">
                    {libro.precio === 0 ? "$0 (GRATIS)" : formatoPesos(libro.precio)}
                </Card.Text>

                {agregarAlCarrito && (
                    <Button variant="warning" className="mt-auto" onClick={() => agregarAlCarrito(libro, 1)}>
                        Añadir
                    </Button>
                )}
            </Card.Body>
        </Card>
    );
}

export default TarjetaLibro;
