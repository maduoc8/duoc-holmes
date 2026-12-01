import { useEffect, useState } from "react";
import { Row, Col, Card, Form, Button, Alert, Image } from "react-bootstrap";
import ErroresApi from "../components/ErroresApi";
import { enviarMensaje, listarMotivos, obtenerTienda } from "../api";

function correoValido(correo) {
    const partes = correo.trim().toLowerCase().split("@");
    return partes.length === 2 && partes[0] !== "" && ["duoc.cl", "profesor.duoc.cl", "gmail.com"].includes(partes[1]);
}

function Contacto() {
    const [motivos, setMotivos] = useState([]);
    const [tienda, setTienda] = useState(null);
    const [nombre, setNombre] = useState("");
    const [correo, setCorreo] = useState("");
    const [motivo, setMotivo] = useState("");
    const [comentario, setComentario] = useState("");
    const [enviado, setEnviado] = useState(false);
    const [mensaje, setMensaje] = useState("");
    const [error, setError] = useState(null);
    const [enviando, setEnviando] = useState(false);

    useEffect(() => {
        listarMotivos().then(setMotivos).catch(e => setError(e));
        obtenerTienda().then(setTienda).catch(e => setError(e));
    }, []);

    const errorNombre = nombre.trim() === "" ? "El nombre es obligatorio." : "";
    const errorCorreo = correo && !correoValido(correo) ? "Use un correo @duoc.cl, @profesor.duoc.cl o @gmail.com." : "";
    const errorMotivo = motivo === "" ? "Debe seleccionar un motivo." : "";
    const errorComentario = comentario.trim() === "" ? "El comentario es obligatorio." : "";

    async function enviar(e) {
        e.preventDefault();
        setEnviado(true);
        setError(null);

        if (errorNombre || errorCorreo || errorMotivo || errorComentario) {
            setMensaje("");
            return;
        }

        setEnviando(true);
        try {
            await enviarMensaje({
                nombre: nombre.trim(),
                correo: correo.trim() || null,
                motivo,
                comentario: comentario.trim()
            });
            setMensaje("Mensaje enviado correctamente. Te responderemos a la brevedad.");
            setNombre("");
            setCorreo("");
            setMotivo("");
            setComentario("");
            setEnviado(false);
        } catch (err) {
            setMensaje("");
            setError(err);
        } finally {
            setEnviando(false);
        }
    }

    return (
        <main>
            <div className="text-center mb-4">
                <Image src="/img/branding/logo-grande.svg" alt="Logo de Duoc Holmes" width="220" height="140" />
                <p className="fw-bold mt-2">Duoc Holmes</p>
            </div>

            <Row className="justify-content-center">
                <Col md={8} lg={6}>
                    <Card className="mb-4 shadow-sm">
                        <Card.Header as="h1" className="fs-5 bg-dark text-warning">Formulario de contacto</Card.Header>
                        <Card.Body>
                            <Form noValidate onSubmit={enviar}>
                                <Form.Group className="mb-3" controlId="nombre">
                                    <Form.Label>Nombre completo</Form.Label>
                                    <Form.Control type="text" maxLength={100} value={nombre} onChange={e => setNombre(e.target.value)} isInvalid={enviado && errorNombre !== ""} />
                                    <Form.Control.Feedback type="invalid">{errorNombre}</Form.Control.Feedback>
                                </Form.Group>

                                <Form.Group className="mb-3" controlId="correo">
                                    <Form.Label>Correo</Form.Label>
                                    <Form.Control type="email" maxLength={100} value={correo} onChange={e => setCorreo(e.target.value)} isInvalid={errorCorreo !== ""} />
                                    <Form.Text>Opcional. Sólo dominios @duoc.cl, @profesor.duoc.cl y @gmail.com</Form.Text>
                                    <Form.Control.Feedback type="invalid">{errorCorreo}</Form.Control.Feedback>
                                </Form.Group>

                                <Form.Group className="mb-3" controlId="motivo">
                                    <Form.Label>Motivo</Form.Label>
                                    <Form.Select value={motivo} onChange={e => setMotivo(e.target.value)} isInvalid={enviado && errorMotivo !== ""}>
                                        <option value="">-- Seleccione el motivo --</option>
                                        {motivos.map(m => (
                                            <option key={m.codigo} value={m.codigo}>{m.nombre}</option>
                                        ))}
                                    </Form.Select>
                                    <Form.Control.Feedback type="invalid">{errorMotivo}</Form.Control.Feedback>
                                </Form.Group>

                                <Form.Group className="mb-3" controlId="comentario">
                                    <Form.Label>Comentario</Form.Label>
                                    <Form.Control as="textarea" rows={6} maxLength={500} value={comentario} onChange={e => setComentario(e.target.value)} isInvalid={enviado && errorComentario !== ""} />
                                    <Form.Text>Máximo 500 caracteres. Quedan {500 - comentario.length}.</Form.Text>
                                    <Form.Control.Feedback type="invalid">{errorComentario}</Form.Control.Feedback>
                                </Form.Group>

                                {mensaje && <Alert variant="success">{mensaje}</Alert>}
                                <ErroresApi error={error} />

                                <div className="text-center">
                                    <Button type="submit" variant="warning" disabled={enviando}>
                                        {enviando ? "Enviando..." : "Enviar mensaje"}
                                    </Button>
                                </div>
                            </Form>
                        </Card.Body>
                    </Card>

                    {tienda && (
                        <section>
                            <h2 className="fs-4">Otros canales</h2>
                            <address>
                                {tienda.direccion}<br />
                                Teléfono: <a href={`tel:${tienda.telefono.replace(/\s/g, "")}`} className="link-dark">{tienda.telefono}</a><br />
                                Correo: <a href={`mailto:${tienda.correo}`} className="link-dark">{tienda.correo}</a>
                            </address>
                            <p>{tienda.horario}</p>
                        </section>
                    )}
                </Col>
            </Row>
        </main>
    );
}

export default Contacto;
