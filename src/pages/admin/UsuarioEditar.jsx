import { useEffect, useState } from "react";
import { Button } from "react-bootstrap";
import { Link } from "react-router";
import FormularioUsuario from "../../components/FormularioUsuario";
import EstadoCarga from "../../components/EstadoCarga";
import { obtenerUsuario } from "../../api";

function UsuarioEditar({ id }) {
    const [usuario, setUsuario] = useState(null);
    const [error, setError] = useState("");

    useEffect(() => {
        obtenerUsuario(id).then(setUsuario).catch(e => setError(e.message));
    }, [id]);

    return (
        <>
            <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 border-bottom border-warning border-2 pb-2 mb-4">
                <h1 className="h3 m-0">Editar usuario</h1>
                <div className="d-flex flex-wrap gap-2">
                    <Button as={Link} to={`/admin/usuarios/${id}`} variant="outline-dark">Ver ficha</Button>
                    <Button as={Link} to="/admin/usuarios" variant="outline-dark">Volver al listado</Button>
                </div>
            </div>

            <main>
                {usuario && !error
                    ? <FormularioUsuario usuario={usuario} esNuevo={false} />
                    : <EstadoCarga error={error} />}
            </main>
        </>
    );
}

export default UsuarioEditar;
