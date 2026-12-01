import { Row, Col, Card, Nav, Table } from "react-bootstrap";

function Nosotros() {
    return (
        <Row className="g-4">
            <Col as="aside" md={3}>
                <Card body>
                    <h2 className="fs-6">En esta página</h2>
                    <Nav className="flex-column">
                        <Nav.Link href="#quienes-somos" className="link-dark px-0">Quiénes somos</Nav.Link>
                        <Nav.Link href="#mision" className="link-dark px-0">Misión y visión</Nav.Link>
                        <Nav.Link href="#valores" className="link-dark px-0">Nuestros valores</Nav.Link>
                        <Nav.Link href="#tecnologias" className="link-dark px-0">Tecnologías del proyecto</Nav.Link>
                    </Nav>
                </Card>
            </Col>

            <Col as="main" md={9}>
                <h1 className="mb-4">Nosotros</h1>

                <section id="quienes-somos" className="mb-4">
                    <h2>Quiénes somos</h2>
                    <p>
                        Duoc Holmes nació en 2026 como un proyecto de estudiantes de Duoc UC
                        con dos aficiones en común: la lectura y las novelas de detectives. De
                        ahí el nombre: queríamos una librería que investigara cada estantería
                        como lo haría Sherlock Holmes, hasta dar con el libro preciso para cada
                        lector.
                    </p>
                    <p>
                        Trabajamos con editoriales chilenas y distribuidoras internacionales,
                        y ponemos especial cuidado en mantener vivo el catálogo de autores
                        chilenos, desde los clásicos del siglo XIX hasta la narrativa actual.
                    </p>
                </section>

                <section id="mision" className="mb-4">
                    <h2>Misión y visión</h2>
                    <Row className="g-3">
                        <Col md={6}>
                            <Card body className="h-100 border-warning">
                                <h3 className="fs-5">Misión</h3>
                                <p className="mb-0">
                                    Acercar buenos libros a todos los lectores de Chile, con un
                                    catálogo curado, recomendaciones honestas y despachos rápidos
                                    a cualquier región del país.
                                </p>
                            </Card>
                        </Col>
                        <Col md={6}>
                            <Card body className="h-100 border-warning">
                                <h3 className="fs-5">Visión</h3>
                                <p className="mb-0">
                                    Ser la librería online de referencia en Chile para descubrir
                                    literatura chilena y universal al año 2030.
                                </p>
                            </Card>
                        </Col>
                    </Row>
                </section>

                <section id="valores" className="mb-4">
                    <h2>Nuestros valores</h2>
                    <ul>
                        <li><strong>Curiosidad:</strong> cada recomendación nace de haber leído el libro.</li>
                        <li><strong>Autores chilenos primero:</strong> siempre hay un espacio destacado para nuestra literatura.</li>
                        <li><strong>Lectura para todos:</strong> ediciones de bolsillo y precios justos.</li>
                        <li><strong>Atención de librero:</strong> si no tenemos tu libro, te ayudamos a encargarlo.</li>
                    </ul>
                </section>

                <section id="tecnologias">
                    <h2>Tecnologías del proyecto</h2>
                    <Table striped bordered hover responsive className="caption-top">
                        <caption>Herramientas usadas en el proyecto</caption>
                        <thead className="table-dark">
                            <tr>
                                <th>Área</th>
                                <th>Herramienta</th>
                                <th>Uso en el proyecto</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>Estructura</td>
                                <td>React + Vite</td>
                                <td>Componentes JSX para las vistas de la tienda y del administrador.</td>
                            </tr>
                            <tr>
                                <td>Navegación</td>
                                <td>React Router</td>
                                <td>Rutas reales para cada página, con parámetros para el detalle y los filtros del catálogo.</td>
                            </tr>
                            <tr>
                                <td>Estilos</td>
                                <td>Bootstrap + React-Bootstrap</td>
                                <td>Componentes de React-Bootstrap y clases de Bootstrap, sin hojas CSS propias.</td>
                            </tr>
                            <tr>
                                <td>Interacción</td>
                                <td>JavaScript (ES6)</td>
                                <td>Validación de formularios, búsqueda de libros y carrito.</td>
                            </tr>
                            <tr>
                                <td>Backend</td>
                                <td>Spring Boot (API REST)</td>
                                <td>Libros, categorías, países, idiomas, usuarios, pedidos, blogs, regiones, comunas y mensajes de contacto.</td>
                            </tr>
                            <tr>
                                <td>Base de datos</td>
                                <td>H2 + Spring Data JPA</td>
                                <td>Guarda todos los datos de la librería, incluidas las portadas que sube el administrador.</td>
                            </tr>
                            <tr>
                                <td>Documentación</td>
                                <td>Swagger (OpenAPI)</td>
                                <td>Describe y permite probar todos los endpoints de la API.</td>
                            </tr>
                            <tr>
                                <td>Persistencia local</td>
                                <td>localStorage y sessionStorage</td>
                                <td>Guardan el carrito entre visitas y la sesión al recargar la página.</td>
                            </tr>
                            <tr>
                                <td>Control de versiones</td>
                                <td>Git + GitHub</td>
                                <td>Repositorio público con commits por integrante.</td>
                            </tr>
                        </tbody>
                    </Table>
                </section>
            </Col>
        </Row>
    );
}

export default Nosotros;
