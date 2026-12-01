import { Button } from "react-bootstrap";
import { Link } from "react-router";
import FormularioLibro from "../../components/FormularioLibro";

const libroVacio = {
    codigo: "",
    categoria: null,
    titulo: "",
    autor: "",
    pais: null,
    idioma: null,
    editorial: "",
    anioPublicacion: "",
    formato: "",
    descripcion: "",
    precio: "",
    stock: "",
    stockCritico: "",
    destacado: false,
    publicado: true
};

function LibroNuevo() {
    return (
        <>
            <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 border-bottom border-warning border-2 pb-2 mb-4">
                <h1 className="h3 m-0">Nuevo libro</h1>
                <Button as={Link} to="/admin/libros" variant="outline-dark">Volver al listado</Button>
            </div>

            <main>
                <FormularioLibro libro={libroVacio} esNuevo={true} />
            </main>
        </>
    );
}

export default LibroNuevo;
