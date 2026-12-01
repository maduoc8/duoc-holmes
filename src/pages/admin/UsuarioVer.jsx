import { useEffect, useState } from "react";
import { Row, Col, Button, Breadcrumb, Image, Table } from "react-bootstrap";
import { Link } from "react-router";
import EstadoCarga from "../../components/EstadoCarga";
import { listarTiposUsuario, obtenerUsuario } from "../../api";
import { formatoFecha, formatoFechaHora } from "../../formato";

function marca(permitido) {
    return permitido ? "Sí" : "—";
}

function UsuarioVer({ id }) {
    const [usuario, setUsuario] = useState(null);
    const [tipos, setTipos] = useState(null);
    const [error, setError] = useState("");

    useEffect(() => {
        obtenerUsuario(id).then(setUsuario).catch(e => setError(e.message));
        listarTiposUsuario().then(setTipos).catch(e => setError(e.message));
    }, [id]);

    if (!usuario || !tipos || error) return <EstadoCarga error={error} />;

    const tipo = tipos.find(t => t.codigo === usuario.tipo);

    return (
        <>
            <div className="d-flex justify-content-between align-items-center flex-wrap gap-2 border-bottom border-warning border-2 pb-2 mb-4">
                <h1 className="h3 m-0">{usuario.nombre} {usuario.apellidos}</h1>
                <div className="d-flex flex-wrap gap-2">
                    <Button as={Link} to={`/admin/usuarios/${id}/editar`} variant="warning">Editar</Button>
                    <Button as={Link} to="/admin/usuarios" variant="outline-dark">Volver al listado</Button>
                </div>
            </div>

            <main>
                <Breadcrumb>
                    <Breadcrumb.Item linkAs={Link} linkProps={{ to: "/admin", className: "link-dark" }}>Dashboard</Breadcrumb.Item>
                    <Breadcrumb.Item linkAs={Link} linkProps={{ to: "/admin/usuarios", className: "link-dark" }}>Usuarios</Breadcrumb.Item>
                    <Breadcrumb.Item active>{usuario.run}</Breadcrumb.Item>
                </Breadcrumb>

                <section className="mb-4">
                    <h2 className="h5">Ficha del usuario</h2>
                    <Image src="/img/branding/logo.svg" alt="Avatar del usuario" width="120" height="120" rounded thumbnail className="mb-3" />
                    <Row as="dl">
                        <Col as="dt" sm={4} lg={3}>Run</Col>
                        <Col as="dd" sm={8} lg={9}>{usuario.run}</Col>
                        <Col as="dt" sm={4} lg={3}>Nombre</Col>
                        <Col as="dd" sm={8} lg={9}>{usuario.nombre}</Col>
                        <Col as="dt" sm={4} lg={3}>Apellidos</Col>
                        <Col as="dd" sm={8} lg={9}>{usuario.apellidos}</Col>
                        <Col as="dt" sm={4} lg={3}>Correo</Col>
                        <Col as="dd" sm={8} lg={9}><a href={"mailto:" + usuario.correo} className="link-dark">{usuario.correo}</a></Col>
                        <Col as="dt" sm={4} lg={3}>Fecha de nacimiento</Col>
                        <Col as="dd" sm={8} lg={9}>{formatoFecha(usuario.fechaNacimiento)}</Col>
                        <Col as="dt" sm={4} lg={3}>Tipo de usuario</Col>
                        <Col as="dd" sm={8} lg={9}>{tipo ? `${tipo.nombre} (${tipo.descripcion})` : usuario.tipo}</Col>
                        <Col as="dt" sm={4} lg={3}>Región</Col>
                        <Col as="dd" sm={8} lg={9}>{usuario.comuna.region.nombre}</Col>
                        <Col as="dt" sm={4} lg={3}>Comuna</Col>
                        <Col as="dd" sm={8} lg={9}>{usuario.comuna.nombre}</Col>
                        <Col as="dt" sm={4} lg={3}>Dirección</Col>
                        <Col as="dd" sm={8} lg={9}>{usuario.direccion}</Col>
                        <Col as="dt" sm={4} lg={3}>Teléfono</Col>
                        <Col as="dd" sm={8} lg={9}>{usuario.telefono ?? "—"}</Col>
                        <Col as="dt" sm={4} lg={3}>Fecha de registro</Col>
                        <Col as="dd" sm={8} lg={9}>{formatoFecha(usuario.fechaRegistro)}</Col>
                        <Col as="dt" sm={4} lg={3}>Último acceso</Col>
                        <Col as="dd" sm={8} lg={9}>{formatoFechaHora(usuario.ultimoAcceso)}</Col>
                    </Row>
                </section>

                {tipo && (
                    <section>
                        <h2 className="h5">Permisos del perfil</h2>
                        <Table striped bordered hover responsive size="sm" className="caption-top">
                            <caption>Accesos asociados al perfil {tipo.nombre}</caption>
                            <thead>
                                <tr>
                                    <th>Módulo</th>
                                    <th>Ver</th>
                                    <th>Crear</th>
                                    <th>Editar</th>
                                    <th>Eliminar</th>
                                </tr>
                            </thead>
                            <tbody>
                                {tipo.permisos.map(permiso => (
                                    <tr key={permiso.modulo}>
                                        <th>{permiso.modulo}</th>
                                        <td>{marca(permiso.ver)}</td>
                                        <td>{marca(permiso.crear)}</td>
                                        <td>{marca(permiso.editar)}</td>
                                        <td>{marca(permiso.eliminar)}</td>
                                    </tr>
                                ))}
                            </tbody>
                        </Table>
                    </section>
                )}
            </main>
        </>
    );
}

export default UsuarioVer;
