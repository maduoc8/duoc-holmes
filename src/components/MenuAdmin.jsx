import { Nav, Button } from "react-bootstrap";
import { Link, useLocation } from "react-router";

function MenuAdmin({ cerrarSesion }) {
    const { pathname } = useLocation();

    function variante(activo) {
        return activo ? "warning" : "outline-dark";
    }

    return (
        <nav>
            <Link to="/admin" className="d-flex align-items-center gap-2 mb-4 fw-bold link-dark text-decoration-none">
                <img src="/img/branding/logo.svg" alt="" width="30" height="30" />
                Duoc Holmes
            </Link>

            <div className="d-grid gap-2">
                <Button as={Link} to="/admin" variant={variante(pathname === "/admin")} className="text-start">
                    Dashboard
                </Button>
                <Button as={Link} to="/admin/libros" variant={variante(pathname.startsWith("/admin/libros"))} className="text-start">
                    Libros
                </Button>
                <Button as={Link} to="/admin/usuarios" variant={variante(pathname.startsWith("/admin/usuarios"))} className="text-start">
                    Usuarios
                </Button>
                <Button as={Link} to="/admin/pedidos" variant={variante(pathname === "/admin/pedidos")} className="text-start">
                    Pedidos
                </Button>
            </div>

            <hr />

            <Nav className="flex-column">
                <Nav.Link as={Link} to="/" className="link-dark px-0">Ir a la tienda</Nav.Link>
                <Nav.Link as="button" onClick={cerrarSesion} className="link-dark px-0 text-start">Cerrar sesión</Nav.Link>
            </Nav>
        </nav>
    );
}

export default MenuAdmin;
