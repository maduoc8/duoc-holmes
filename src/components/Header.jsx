import { Navbar, Nav, Container } from "react-bootstrap";
import { Link, NavLink, useLocation } from "react-router";

function Header({ cantidad, sesion, cerrarSesion }) {
    const { pathname } = useLocation();

    return (
        <>
            <Navbar bg="dark" data-bs-theme="dark" expand="md">
                <Container>
                    <Navbar.Brand as={Link} to="/" className="d-flex align-items-center gap-2 fw-bold text-warning">
                        <img src="/img/branding/logo.svg" alt="" width="30" height="30" />
                        Duoc Holmes
                    </Navbar.Brand>

                    <Navbar.Toggle aria-controls="menu-principal" />
                    <Navbar.Collapse id="menu-principal">
                        <Nav className="me-auto">
                            <Nav.Link as={NavLink} to="/" end>Home</Nav.Link>
                            <Nav.Link as={NavLink} to="/libros">Libros</Nav.Link>
                            <Nav.Link as={NavLink} to="/nosotros">Nosotros</Nav.Link>
                            <Nav.Link as={NavLink} to="/blogs">Blogs</Nav.Link>
                            <Nav.Link as={NavLink} to="/contacto">Contacto</Nav.Link>
                        </Nav>

                        <Nav className="align-items-md-center">
                            {sesion && <Navbar.Text className="me-md-2">Hola, {sesion.nombre}</Navbar.Text>}
                            {sesion?.tipo === "administrador" && (
                                <Nav.Link as={Link} to="/admin">Panel admin</Nav.Link>
                            )}
                            {sesion && <Nav.Link as="button" className="text-start" onClick={cerrarSesion}>Cerrar sesión</Nav.Link>}
                            <Nav.Link as={NavLink} to="/carrito" className="d-flex align-items-center gap-2">
                                <img src="/img/iconos/icono-carrito.svg" alt="" width="30" height="30" className="bg-warning rounded-circle p-1" />
                                Carrito ({cantidad})
                            </Nav.Link>
                        </Nav>
                    </Navbar.Collapse>
                </Container>
            </Navbar>

            {!sesion && (pathname === "/" || pathname === "/libros") && (
                <div className="bg-body-tertiary border-bottom py-2">
                    <Container className="d-flex justify-content-end gap-2 small">
                        <Link to="/login" className="link-dark">Iniciar sesión</Link>
                        <span>|</span>
                        <Link to="/registro" className="link-dark">Registrar usuario</Link>
                    </Container>
                </div>
            )}
        </>
    );
}

export default Header;
