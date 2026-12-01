import { Alert, Spinner } from "react-bootstrap";

function EstadoCarga({ error }) {
    if (error) return <Alert variant="danger">{error}</Alert>;

    return (
        <div className="d-flex align-items-center gap-2 text-muted my-4">
            <Spinner animation="border" size="sm" variant="warning" />
            Cargando...
        </div>
    );
}

export default EstadoCarga;
