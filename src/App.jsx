import { useEffect, useState } from "react";
import { Routes, Route, Navigate, useLocation, useNavigate, useParams } from "react-router";
import PlantillaTienda from "./components/PlantillaTienda";
import PlantillaAdmin from "./components/PlantillaAdmin";
import Inicio from "./pages/Inicio";
import Libros from "./pages/Libros";
import DetalleLibro from "./pages/DetalleLibro";
import Nosotros from "./pages/Nosotros";
import Blogs from "./pages/Blogs";
import DetalleBlog from "./pages/DetalleBlog";
import Contacto from "./pages/Contacto";
import Login from "./pages/Login";
import Registro from "./pages/Registro";
import Carrito from "./pages/Carrito";
import Dashboard from "./pages/admin/Dashboard";
import AdminLibros from "./pages/admin/AdminLibros";
import LibroNuevo from "./pages/admin/LibroNuevo";
import LibroVer from "./pages/admin/LibroVer";
import LibroEditar from "./pages/admin/LibroEditar";
import AdminUsuarios from "./pages/admin/AdminUsuarios";
import UsuarioNuevo from "./pages/admin/UsuarioNuevo";
import UsuarioVer from "./pages/admin/UsuarioVer";
import UsuarioEditar from "./pages/admin/UsuarioEditar";
import AdminPedidos from "./pages/admin/AdminPedidos";

function cargarCarrito() {
    const guardado = JSON.parse(localStorage.getItem("carrito")) || [];
    return guardado.filter(linea => Number.isInteger(linea.id));
}

function leerDeSesion(clave) {
    try {
        return JSON.parse(sessionStorage.getItem(clave));
    } catch {
        return null;
    }
}

function ConId({ pagina: Pagina, ...props }) {
    const { id } = useParams();
    return <Pagina key={id} id={id} {...props} />;
}

function App() {
    const navigate = useNavigate();
    const location = useLocation();
    const [carrito, setCarrito] = useState(cargarCarrito);
    const [aviso, setAviso] = useState({ texto: "", clave: "" });
    const [sesion, setSesion] = useState(() => leerDeSesion("sesion"));

    useEffect(() => {
        window.scrollTo(0, 0);
    }, [location.pathname]);

    const mensaje = aviso.clave === location.key ? aviso.texto : "";

    function setMensaje(texto) {
        setAviso({ texto, clave: location.key });
    }

    function iniciarSesion(usuario) {
        const datos = {
            id: usuario.id,
            nombre: usuario.nombre,
            apellidos: usuario.apellidos,
            correo: usuario.correo,
            tipo: usuario.tipo
        };
        setSesion(datos);
        sessionStorage.setItem("sesion", JSON.stringify(datos));
    }

    function guardarCarrito(nuevoCarrito) {
        setCarrito(nuevoCarrito);
        localStorage.setItem("carrito", JSON.stringify(nuevoCarrito));
    }

    function agregarAlCarrito(libro, cantidad) {
        const linea = carrito.find(l => l.id === libro.id);
        const cantidadActual = linea ? linea.cantidad : 0;

        if (cantidadActual + cantidad > libro.stock) {
            setMensaje(`No hay más stock disponible de ${libro.titulo}. Máximo: ${libro.stock}.`);
            return;
        }

        if (linea) {
            guardarCarrito(carrito.map(l => l.id === libro.id ? { ...l, cantidad: l.cantidad + cantidad } : l));
        } else {
            guardarCarrito([...carrito, { id: libro.id, cantidad }]);
        }
        setMensaje(`${libro.titulo} fue agregado al carrito.`);
    }

    function eliminarDelCarrito(id) {
        guardarCarrito(carrito.filter(l => l.id !== id));
    }

    function cambiarCantidad(libro, cantidad) {
        if (cantidad <= 0) {
            eliminarDelCarrito(libro.id);
            return;
        }
        if (cantidad > libro.stock) {
            setMensaje(`No puedes superar el stock disponible de ${libro.stock} unidades.`);
            return;
        }
        guardarCarrito(carrito.map(l => l.id === libro.id ? { ...l, cantidad } : l));
    }

    function vaciarCarrito() {
        guardarCarrito([]);
    }

    function cerrarSesion() {
        setSesion(null);
        sessionStorage.removeItem("sesion");
        navigate("/login");
    }

    let cantidadTotal = 0;
    for (const linea of carrito) {
        cantidadTotal += linea.cantidad;
    }

    const esAdministrador = sesion?.tipo === "administrador";

    return (
        <Routes>
            <Route path="/admin" element={esAdministrador ? <PlantillaAdmin cerrarSesion={cerrarSesion} /> : <Navigate to="/login" replace />}>
                <Route index element={<Dashboard sesion={sesion} />} />
                <Route path="libros" element={<AdminLibros />} />
                <Route path="libros/nuevo" element={<LibroNuevo />} />
                <Route path="libros/:id" element={<ConId pagina={LibroVer} />} />
                <Route path="libros/:id/editar" element={<ConId pagina={LibroEditar} />} />
                <Route path="usuarios" element={<AdminUsuarios />} />
                <Route path="usuarios/nuevo" element={<UsuarioNuevo />} />
                <Route path="usuarios/:id" element={<ConId pagina={UsuarioVer} />} />
                <Route path="usuarios/:id/editar" element={<ConId pagina={UsuarioEditar} />} />
                <Route path="pedidos" element={<AdminPedidos />} />
                <Route path="*" element={<Navigate to="/admin" replace />} />
            </Route>

            <Route
                path="/"
                element={
                    <PlantillaTienda
                        cantidad={cantidadTotal}
                        sesion={sesion}
                        cerrarSesion={cerrarSesion}
                        mensaje={mensaje}
                        cerrarMensaje={() => setMensaje("")}
                    />
                }
            >
                <Route index element={<Inicio />} />
                <Route path="libros" element={<Libros agregarAlCarrito={agregarAlCarrito} />} />
                <Route path="libros/:id" element={<ConId pagina={DetalleLibro} agregarAlCarrito={agregarAlCarrito} />} />
                <Route path="nosotros" element={<Nosotros />} />
                <Route path="blogs" element={<Blogs />} />
                <Route path="blogs/:id" element={<ConId pagina={DetalleBlog} />} />
                <Route path="contacto" element={<Contacto />} />
                <Route path="login" element={<Login onIniciarSesion={iniciarSesion} />} />
                <Route path="registro" element={<Registro />} />
                <Route
                    path="carrito"
                    element={
                        <Carrito
                            carrito={carrito}
                            sesion={sesion}
                            cambiarCantidad={cambiarCantidad}
                            eliminarDelCarrito={eliminarDelCarrito}
                            vaciarCarrito={vaciarCarrito}
                        />
                    }
                />
                <Route path="*" element={<Navigate to="/" replace />} />
            </Route>
        </Routes>
    );
}

export default App;
