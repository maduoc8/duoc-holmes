import { Container, Row, Col } from "react-bootstrap";
import { Outlet } from "react-router";
import MenuAdmin from "./MenuAdmin";

function PlantillaAdmin({ cerrarSesion }) {
    return (
        <Container fluid>
            <Row>
                <Col md={3} lg={2} className="bg-body-tertiary border-end p-3">
                    <MenuAdmin cerrarSesion={cerrarSesion} />
                </Col>
                <Col md={9} lg={10} className="p-4 min-vh-100">
                    <Outlet />
                    <footer className="mt-5 pt-3 border-top text-muted">
                        <small>Panel de administración · Duoc Holmes · DSY1104</small>
                    </footer>
                </Col>
            </Row>
        </Container>
    );
}

export default PlantillaAdmin;
