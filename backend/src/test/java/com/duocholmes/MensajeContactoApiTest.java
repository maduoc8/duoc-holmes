package com.duocholmes;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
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
}
