import { Container, Alert } from "react-bootstrap";
import { Outlet } from "react-router";
import Header from "./Header";
import Footer from "./Footer";

function PlantillaTienda({ cantidad, sesion, cerrarSesion, mensaje, cerrarMensaje }) {
    return (
        <>
            <Header cantidad={cantidad} sesion={sesion} cerrarSesion={cerrarSesion} />
            <Container className="py-4">
                {mensaje && (
                    <Alert variant="info" dismissible onClose={cerrarMensaje}>
                        {mensaje}
                    </Alert>
                )}
                <Outlet />
            </Container>
            <Footer />
        </>
    );
}

export default PlantillaTienda;
