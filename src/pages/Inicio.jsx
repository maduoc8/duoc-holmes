import { useEffect, useState } from "react";
import { Row, Col, Button, Image } from "react-bootstrap";
import { Link } from "react-router";
import TarjetaLibro from "../components/TarjetaLibro";
import EstadoCarga from "../components/EstadoCarga";
import { listarLibros } from "../api";

function Inicio() {
    const [libros, setLibros] = useState(null);
    const [error, setError] = useState("");

    useEffect(() => {
        listarLibros(true).then(setLibros).catch(e => setError(e.message));
    }, []);

    const destacados = (libros ?? []).filter(libro => libro.destacado);

    return (
        <main>
            <section className="p-4 mb-5 bg-warning-subtle border border-warning-subtle rounded">
                <Row className="align-items-center g-4">
                    <Col md={6}>
                        <h1 className="fw-bold">LIBRERÍA ONLINE</h1>
                        <p className="lead">
                            En Duoc Holmes investigamos cada estantería para traerte lo mejor de
                            la literatura chilena y universal: narrativa, poesía, misterio y
                            libros para los más chicos. Elige tu próximo caso y te lo
                            despachamos a todo Chile.
                        </p>
                        <Button as={Link} to="/libros" variant="dark" size="lg">Ver libros</Button>
                    </Col>

                    <Col md={6}>
                        <Image src="/img/branding/logo-grande.svg" alt="Logo de Duoc Holmes" rounded height="320" className="w-100 object-fit-contain" />
                    </Col>
                </Row>
            </section>

            <section>
                <h2 className="mb-3">Libros destacados</h2>
                {(!libros || error) && <EstadoCarga error={error} />}
                <Row xs={1} sm={2} lg={4} className="g-4">
                    {destacados.map(libro => (
                        <Col key={libro.id}>
                            <TarjetaLibro libro={libro} />
                        </Col>
                    ))}
                </Row>
                <div className="text-center mt-4">
                    <Button as={Link} to="/libros" variant="outline-dark">Ver el catálogo completo</Button>
                </div>
            </section>
        </main>
    );
}

export default Inicio;
