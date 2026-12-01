import { useEffect, useState } from "react";
import { Button } from "react-bootstrap";
import { Link } from "react-router";
import FormularioLibro from "../../components/FormularioLibro";
import EstadoCarga from "../../components/EstadoCarga";
import { obtenerLibro } from "../../api";

function LibroEditar({ id }) {
    const [libro, setLibro] = useState(null);
    const [error, setError] = useState("");

    useEffect(() => {
        obtenerLibro(id).then(setLibro).catch(e => setError(e.message));
    }, [id]);

    return (
        <>
            <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 border-bottom border-warning border-2 pb-2 mb-4">
                <h1 className="h3 m-0">Editar libro</h1>
                <div className="d-flex flex-wrap gap-2">
                    <Button as={Link} to={`/admin/libros/${id}`} variant="outline-dark">Ver ficha</Button>
                    <Button as={Link} to="/admin/libros" variant="outline-dark">Volver al listado</Button>
                </div>
            </div>

            <main>
                {libro && !error
                    ? <FormularioLibro libro={libro} esNuevo={false} />
                    : <EstadoCarga error={error} />}
            </main>
        </>
    );
}

export default LibroEditar;
