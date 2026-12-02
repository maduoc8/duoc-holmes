package com.duocholmes;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BlogApiTest extends ApiTestBase {

	private static String blogJson(String titulo, String libro, String bloques) {
		return """
				{"titulo":"%s","resumen":"Un resumen breve del artículo","tema":"Datos curiosos","minutosLectura":4,
				 "fechaPublicacion":"2026-08-12","libro":%s,"bloques":[%s]}
				""".formatted(titulo, libro, bloques);
	}

	private static String bloque(String tipo, String texto) {
		return """
				{"tipo":"%s","texto":"%s"}""".formatted(tipo, texto);
	}

	@Test
	void crearObtenerActualizarYEliminarBlog() throws Exception {
		long libro = crearLibro();
		long id = idCreado(postJson("/api/blogs", blogJson("Caso curioso de prueba", "{\"id\":" + libro + "}",
				bloque("parrafo", "Primer párrafo") + "," + bloque("subtitulo", "Un subtítulo") + "," + bloque("item", "Un ítem")))
				.andExpect(jsonPath("$.titulo").value("Caso curioso de prueba"))
				.andExpect(jsonPath("$.libro.id").value((int) libro))
				.andExpect(jsonPath("$.bloques[*].tipo", contains("parrafo", "subtitulo", "item"))), "/api/blogs");

		get("/api/blogs/" + id)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.bloques", hasSize(3)))
				.andExpect(jsonPath("$.fechaPublicacion").value("2026-08-12"));

		putJson("/api/blogs/" + id, blogJson("Caso curioso editado", "null", bloque("parrafo", "Texto nuevo")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value((int) id))
				.andExpect(jsonPath("$.titulo").value("Caso curioso editado"))
				.andExpect(jsonPath("$.libro").value(nullValue()))
				.andExpect(jsonPath("$.bloques", hasSize(1)))
				.andExpect(jsonPath("$.bloques[0].texto").value("Texto nuevo"));
		get("/api/blogs/" + id).andExpect(jsonPath("$.bloques[*].texto", contains("Texto nuevo")));

		delete("/api/blogs/" + id).andExpect(status().isNoContent());
		get("/api/blogs/" + id).andExpect(status().isNotFound());
		get("/api/libros/" + libro).andExpect(status().isOk());
	}

	@Test
	void crearBlog_sinLibroNiFecha_usaLaFechaDeHoy() throws Exception {
		long id = idCreado(postJson("/api/blogs", """
				{"titulo":"Sin libro","resumen":"Resumen","tema":"Noticias","minutosLectura":2,
				 "bloques":[{"tipo":"parrafo","texto":"Hola"}]}
				""")
				.andExpect(jsonPath("$.libro").value(nullValue()))
				.andExpect(jsonPath("$.fechaPublicacion").value(LocalDate.now().toString())), "/api/blogs");

		delete("/api/blogs/" + id).andExpect(status().isNoContent());
	}

	@Test
	void crearBlog_conLibroInexistente_devuelve404() throws Exception {
		postJson("/api/blogs", blogJson("Libro perdido", "{\"id\":999999}", bloque("parrafo", "Texto")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje").value(containsString("999999")));
		get("/api/blogs").andExpect(jsonPath("$[*].titulo", not(hasItem("Libro perdido"))));
	}

	@Test
	void crearBlog_conDatosInvalidos_devuelve400() throws Exception {
		postJson("/api/blogs", """
				{"titulo":"","resumen":"Resumen","tema":"Noticias","minutosLectura":0,
				 "bloques":[{"tipo":"imagen","texto":""}]}
				""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.titulo").exists())
				.andExpect(jsonPath("$.errores.minutosLectura").exists())
				.andExpect(jsonPath("$.errores['bloques[0].tipo']").exists())
				.andExpect(jsonPath("$.errores['bloques[0].texto']").exists());
	}

	@Test
	void blogInexistente_devuelve404AlActualizarOEliminar() throws Exception {
		putJson("/api/blogs/999999", blogJson("No existe", "null", bloque("parrafo", "Texto")))
				.andExpect(status().isNotFound());
		delete("/api/blogs/999999").andExpect(status().isNotFound());
	}
}
