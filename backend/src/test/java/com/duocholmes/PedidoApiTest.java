package com.duocholmes;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PedidoApiTest extends ApiTestBase {

	private static String pedidoJson(long usuarioId, String items) {
		return """
				{"usuarioId":%d,"items":[%s]}
				""".formatted(usuarioId, items);
	}

	private static String item(long libroId, int cantidad) {
		return """
				{"libroId":%d,"cantidad":%d}""".formatted(libroId, cantidad);
	}

	@Test
	void crearPedido_guardaLasLineasCalculaElTotalYDescuentaStock() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");
		long libro = crearLibro();

		postJson("/api/pedidos", pedidoJson(usuario, item(libro, 3)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.usuario.id").value((int) usuario))
				.andExpect(jsonPath("$.usuario.contrasenaHash").doesNotExist())
				.andExpect(jsonPath("$.detalles", hasSize(1)))
				.andExpect(jsonPath("$.detalles[0].libro.id").value((int) libro))
				.andExpect(jsonPath("$.detalles[0].cantidad").value(3))
				.andExpect(jsonPath("$.detalles[0].precioUnitario").value(1990.0))
				.andExpect(jsonPath("$.subtotal").value(5970.0))
				.andExpect(jsonPath("$.despacho").value(2990.0))
				.andExpect(jsonPath("$.total").value(8960.0));

		get("/api/libros/" + libro).andExpect(jsonPath("$.stock").value(17));
	}

	@Test
	void listarPedidosDeUnUsuario_devuelveSoloLosSuyos() throws Exception {
		long ana = crearUsuario(nuevoCorreo(), "clave123");
		long otro = crearUsuario(nuevoCorreo(), "clave123");
		long libro = crearLibro();
		long pedidoAna = idDe(postJson("/api/pedidos", pedidoJson(ana, item(libro, 1))).andReturn());
		long pedidoOtro = idDe(postJson("/api/pedidos", pedidoJson(otro, item(libro, 1))).andReturn());

		get("/api/pedidos?usuarioId=" + ana)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", contains((int) pedidoAna)));
		get("/api/pedidos")
				.andExpect(jsonPath("$[*].id", hasItems((int) pedidoAna, (int) pedidoOtro)));
		get("/api/pedidos/" + pedidoAna)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.detalles[0].cantidad").value(1));
	}

	@Test
	void crearPedido_sinStockSuficiente_devuelve409YNoDescuentaNada() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");
		long conStock = crearLibro();
		long sinStock = crearLibro();

		postJson("/api/pedidos", pedidoJson(usuario, item(conStock, 2) + "," + item(sinStock, 50)))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("quedan 20")));

		get("/api/libros/" + conStock).andExpect(jsonPath("$.stock").value(20));
		get("/api/pedidos?usuarioId=" + usuario).andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void crearPedido_conElMismoLibroDosVeces_sumaLasCantidades() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");
		long libro = crearLibro();

		postJson("/api/pedidos", pedidoJson(usuario, item(libro, 2) + "," + item(libro, 3)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.detalles", hasSize(1)))
				.andExpect(jsonPath("$.detalles[0].cantidad").value(5));
	}

	@Test
	void crearPedido_conCarritoVacio_devuelve400() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");

		postJson("/api/pedidos", pedidoJson(usuario, ""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.items").value("El carrito está vacío"));
	}

	@Test
	void crearPedido_conCantidadCero_devuelve400() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");

		postJson("/api/pedidos", pedidoJson(usuario, item(crearLibro(), 0)))
				.andExpect(status().isBadRequest());
	}

	@Test
	void crearPedido_conLibroNoPublicado_devuelve400() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");
		long borrador = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "Oculto", primeraCategoria(), false)).andReturn());

		postJson("/api/pedidos", pedidoJson(usuario, item(borrador, 1)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value(containsString("ya no está a la venta")));
	}

	@Test
	void crearPedido_conUsuarioOLibroInexistente_devuelve404() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");

		postJson("/api/pedidos", pedidoJson(999999, item(crearLibro(), 1))).andExpect(status().isNotFound());
		postJson("/api/pedidos", pedidoJson(usuario, item(999999, 1))).andExpect(status().isNotFound());
	}

	@Test
	void eliminarLibroOUsuarioConPedidos_devuelve409() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");
		long libro = crearLibro();
		postJson("/api/pedidos", pedidoJson(usuario, item(libro, 1))).andExpect(status().isCreated());

		delete("/api/libros/" + libro).andExpect(status().isConflict());
		delete("/api/usuarios/" + usuario).andExpect(status().isConflict());
	}

	private static String actualizacionJson(String estado, String direccion, String telefono) {
		String fono = telefono == null ? "null" : "\"" + telefono + "\"";
		return """
				{"estado":"%s","direccionDespacho":"%s","telefonoContacto":%s}
				""".formatted(estado, direccion, fono);
	}

	@Test
	void crearPedido_quedaPagadoConLaDireccionDelUsuario() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");

		postJson("/api/pedidos", pedidoJson(usuario, item(crearLibro(), 1)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.estado").value("pagado"))
				.andExpect(jsonPath("$.direccionDespacho").value("Calle Falsa 123"))
				.andExpect(jsonPath("$.telefonoContacto").value(nullValue()));
	}

	@Test
	void actualizarPedido_cambiaEstadoYDespachoSinTocarLineasNiTotales() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");
		long libro = crearLibro();
		long pedido = idDe(postJson("/api/pedidos", pedidoJson(usuario, item(libro, 3))).andReturn());

		putJson("/api/pedidos/" + pedido, """
				{"estado":"enviado","direccionDespacho":"Av. Siempre Viva 742","telefonoContacto":"+56912345678",
				 "subtotal":1,"despacho":0,"total":1,"detalles":[{"libro":{"id":%d},"cantidad":99}]}
				""".formatted(libro))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value((int) pedido))
				.andExpect(jsonPath("$.estado").value("enviado"))
				.andExpect(jsonPath("$.direccionDespacho").value("Av. Siempre Viva 742"))
				.andExpect(jsonPath("$.telefonoContacto").value("+56912345678"))
				.andExpect(jsonPath("$.detalles", hasSize(1)))
				.andExpect(jsonPath("$.detalles[0].cantidad").value(3))
				.andExpect(jsonPath("$.subtotal").value(5970.0))
				.andExpect(jsonPath("$.total").value(8960.0));

		get("/api/pedidos/" + pedido).andExpect(jsonPath("$.estado").value("enviado"));
		get("/api/libros/" + libro).andExpect(jsonPath("$.stock").value(17));
	}

	@Test
	void anularPedido_devuelveElStockUnaSolaVez() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");
		long libro = crearLibro();
		long otroLibro = crearLibro();
		long pedido = idDe(postJson("/api/pedidos", pedidoJson(usuario, item(libro, 3) + "," + item(otroLibro, 5))).andReturn());
		get("/api/libros/" + libro).andExpect(jsonPath("$.stock").value(17));
		get("/api/libros/" + otroLibro).andExpect(jsonPath("$.stock").value(15));

		putJson("/api/pedidos/" + pedido, actualizacionJson("anulado", "Calle Falsa 123", null))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("anulado"))
				.andExpect(jsonPath("$.total").value(8960.0 + 5 * 1990));
		get("/api/libros/" + libro).andExpect(jsonPath("$.stock").value(20));
		get("/api/libros/" + otroLibro).andExpect(jsonPath("$.stock").value(20));

		putJson("/api/pedidos/" + pedido, actualizacionJson("pagado", "Calle Falsa 123", null))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("anulado")));

		delete("/api/pedidos/" + pedido).andExpect(status().isNoContent());
		get("/api/libros/" + libro).andExpect(jsonPath("$.stock").value(20));
		get("/api/libros/" + otroLibro).andExpect(jsonPath("$.stock").value(20));
	}

	@Test
	void eliminarPedido_devuelveElStockYPermiteEliminarLibroYUsuario() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");
		long libro = crearLibro();
		long pedido = idDe(postJson("/api/pedidos", pedidoJson(usuario, item(libro, 4))).andReturn());
		get("/api/libros/" + libro).andExpect(jsonPath("$.stock").value(16));

		delete("/api/pedidos/" + pedido).andExpect(status().isNoContent());

		get("/api/pedidos/" + pedido).andExpect(status().isNotFound());
		get("/api/libros/" + libro).andExpect(jsonPath("$.stock").value(20));
		delete("/api/libros/" + libro).andExpect(status().isNoContent());
		delete("/api/usuarios/" + usuario).andExpect(status().isNoContent());
	}

	@Test
	void actualizarPedido_conDatosInvalidos_devuelve400() throws Exception {
		long usuario = crearUsuario(nuevoCorreo(), "clave123");
		long pedido = idDe(postJson("/api/pedidos", pedidoJson(usuario, item(crearLibro(), 1))).andReturn());

		putJson("/api/pedidos/" + pedido, actualizacionJson("perdido", "", "123"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.estado").exists())
				.andExpect(jsonPath("$.errores.direccionDespacho").exists())
				.andExpect(jsonPath("$.errores.telefonoContacto").exists());
	}

	@Test
	void pedidoInexistente_devuelve404() throws Exception {
		get("/api/pedidos/999999").andExpect(status().isNotFound());
		putJson("/api/pedidos/999999", actualizacionJson("enviado", "Calle Falsa 123", null)).andExpect(status().isNotFound());
		delete("/api/pedidos/999999").andExpect(status().isNotFound());
	}
}
