package com.duocholmes;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IdiomaApiTest extends ApiTestBase {

	private static String idiomaJson(String nombre) {
		return """
				{"nombre":"%s"}
				""".formatted(nombre);
	}

	private long crearIdioma() throws Exception {
		return idDe(postJson("/api/idiomas", idiomaJson("Idioma de prueba " + siguiente()))
				.andExpect(status().isCreated()).andReturn());
	}

	@Test
	void crearObtenerActualizarYEliminarIdioma() throws Exception {
		int n = siguiente();
		long id = idCreado(postJson("/api/idiomas", idiomaJson("  Idioma de prueba " + n + " "))
				.andExpect(jsonPath("$.nombre").value("Idioma de prueba " + n)), "/api/idiomas");

		get("/api/idiomas/" + id)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Idioma de prueba " + n));

		putJson("/api/idiomas/" + id, idiomaJson("Idioma de prueba editado " + n))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value((int) id))
				.andExpect(jsonPath("$.nombre").value("Idioma de prueba editado " + n));

		delete("/api/idiomas/" + id).andExpect(status().isNoContent());
		get("/api/idiomas/" + id).andExpect(status().isNotFound());
	}

	@Test
	void crearOActualizarIdioma_conNombreRepetido_devuelve409() throws Exception {
		postJson("/api/idiomas", idiomaJson("INGLÉS"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("Ya existe")));

		long id = crearIdioma();
		putJson("/api/idiomas/" + id, idiomaJson("portugués")).andExpect(status().isConflict());
		delete("/api/idiomas/" + id).andExpect(status().isNoContent());
	}

	@Test
	void eliminarIdioma_conLibros_devuelve409() throws Exception {
		long idioma = crearIdioma();
		long libro = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "Libro de prueba", "Autor de Prueba",
				primeraCategoria(), primerPais(), idioma, 2001, true))
				.andExpect(status().isCreated()).andReturn());

		delete("/api/idiomas/" + idioma)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("tiene libros")));

		delete("/api/libros/" + libro).andExpect(status().isNoContent());
		delete("/api/idiomas/" + idioma).andExpect(status().isNoContent());
	}

	@Test
	void idioma_sinNombre_devuelve400() throws Exception {
		postJson("/api/idiomas", idiomaJson(" "))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.nombre").exists());
	}

	@Test
	void idiomaInexistente_devuelve404() throws Exception {
		get("/api/idiomas/999999").andExpect(status().isNotFound());
		putJson("/api/idiomas/999999", idiomaJson("Inexistente " + siguiente())).andExpect(status().isNotFound());
		delete("/api/idiomas/999999").andExpect(status().isNotFound());
	}
}
