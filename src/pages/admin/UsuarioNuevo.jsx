import { Button } from "react-bootstrap";
import { Link } from "react-router";
import FormularioUsuario from "../../components/FormularioUsuario";

const usuarioVacio = {
    run: "",
    nombre: "",
    apellidos: "",
    correo: "",
    fechaNacimiento: "",
    tipo: "",
    comuna: null,
    direccion: "",
    telefono: ""
};

function UsuarioNuevo() {
    return (
        <>
            <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 border-bottom border-warning border-2 pb-2 mb-4">
                <h1 className="h3 m-0">Nuevo usuario</h1>
                <Button as={Link} to="/admin/usuarios" variant="outline-dark">Volver al listado</Button>
            </div>

            <main>
                <FormularioUsuario usuario={usuarioVacio} esNuevo={true} />
            </main>
        </>
    );
}

export default UsuarioNuevo;
