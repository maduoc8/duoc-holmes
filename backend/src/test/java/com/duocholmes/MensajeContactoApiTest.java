package com.duocholmes;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MensajeContactoApiTest extends ApiTestBase {

	@Test
	void enviarMensaje_devuelve201ConFecha() throws Exception {
		postJson("/api/mensajes", """
				{"nombre":"Ana Pérez","correo":null,"motivo":"reclamo","comentario":"Llegó mal el pedido"}
				""")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.motivo").value("reclamo"))
				.andExpect(jsonPath("$.fechaEnvio").exists());
	}

	@Test
	void enviarMensaje_deEncargo_seAcepta() throws Exception {
		postJson("/api/mensajes", """
				{"nombre":"Ana Pérez","correo":"ana@gmail.com","motivo":"encargo","comentario":"Busco una edición antigua de Altazor"}
				""")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.motivo").value("encargo"));
	}

	@Test
	void enviarMensaje_sinComentarioYConMotivoInvalido_devuelve400() throws Exception {
		postJson("/api/mensajes", """
				{"nombre":"Ana","correo":"ana@hotmail.com","motivo":"otro","comentario":""}
				""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.correo").exists())
				.andExpect(jsonPath("$.errores.motivo").exists())
				.andExpect(jsonPath("$.errores.comentario").exists());
	}

	@Test
	void listarMotivos_devuelveLosCincoMotivos() throws Exception {
		get("/api/mensajes/motivos")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].codigo", contains("consulta", "pedido", "encargo", "reclamo", "sugerencia")))
				.andExpect(jsonPath("$[2].nombre").value("Encargar un libro"));
	}

	@Test
	void obtenerActualizarYEliminarMensaje() throws Exception {
		long id = idCreado(postJson("/api/mensajes", """
				{"nombre":"Ana Pérez","correo":"ana@gmail.com","motivo":"consulta","comentario":"¿Tienen Altazor?"}
				"""), "/api/mensajes");
		String fecha = com.jayway.jsonpath.JsonPath.read(
				get("/api/mensajes/" + id).andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.fechaEnvio");

		putJson("/api/mensajes/" + id, """
				{"nombre":"Ana Pérez Soto","correo":null,"motivo":"encargo","comentario":"Quiero encargar Altazor"}
				""")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value((int) id))
				.andExpect(jsonPath("$.nombre").value("Ana Pérez Soto"))
				.andExpect(jsonPath("$.correo").value(nullValue()))
				.andExpect(jsonPath("$.motivo").value("encargo"))
				.andExpect(jsonPath("$.fechaEnvio").value(fecha));

		delete("/api/mensajes/" + id).andExpect(status().isNoContent());
		get("/api/mensajes/" + id).andExpect(status().isNotFound());
	}

	@Test
	void actualizarMensaje_conMotivoInvalido_devuelve400() throws Exception {
		long id = idDe(postJson("/api/mensajes", """
				{"nombre":"Ana","motivo":"reclamo","comentario":"Reclamo"}
				""").andReturn());

		putJson("/api/mensajes/" + id, """
				{"nombre":"Ana","motivo":"otro","comentario":"Reclamo"}
				""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.motivo").exists());
	}

	@Test
	void mensajeInexistente_devuelve404() throws Exception {
		get("/api/mensajes/999999").andExpect(status().isNotFound());
		putJson("/api/mensajes/999999", """
				{"nombre":"Ana","motivo":"consulta","comentario":"Hola"}
				""").andExpect(status().isNotFound());
		delete("/api/mensajes/999999").andExpect(status().isNotFound());
	}
}
