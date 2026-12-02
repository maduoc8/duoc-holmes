package com.duocholmes;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PaisApiTest extends ApiTestBase {

	private static String paisJson(String nombre) {
		return """
				{"nombre":"%s"}
				""".formatted(nombre);
	}

	private long crearPais() throws Exception {
		return idDe(postJson("/api/paises", paisJson("País de prueba " + siguiente()))
				.andExpect(status().isCreated()).andReturn());
	}

	@Test
	void crearObtenerActualizarYEliminarPais() throws Exception {
		int n = siguiente();
		long id = idCreado(postJson("/api/paises", paisJson("  País de prueba " + n + " "))
				.andExpect(jsonPath("$.nombre").value("País de prueba " + n)), "/api/paises");

		get("/api/paises/" + id)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("País de prueba " + n));

		putJson("/api/paises/" + id, paisJson("País de prueba editado " + n))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value((int) id))
				.andExpect(jsonPath("$.nombre").value("País de prueba editado " + n));

		delete("/api/paises/" + id).andExpect(status().isNoContent());
		get("/api/paises/" + id).andExpect(status().isNotFound());
	}

	@Test
	void crearOActualizarPais_conNombreRepetido_devuelve409() throws Exception {
		postJson("/api/paises", paisJson("chile"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("Ya existe")));

		long id = crearPais();
		putJson("/api/paises/" + id, paisJson("REINO UNIDO")).andExpect(status().isConflict());
		delete("/api/paises/" + id).andExpect(status().isNoContent());
	}

	@Test
	void eliminarPais_conLibros_devuelve409() throws Exception {
		long pais = crearPais();
		long libro = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "Libro de prueba", "Autor de Prueba",
				primeraCategoria(), pais, primerIdioma(), 2001, true))
				.andExpect(status().isCreated()).andReturn());

		delete("/api/paises/" + pais)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("tiene libros")));

		delete("/api/libros/" + libro).andExpect(status().isNoContent());
		delete("/api/paises/" + pais).andExpect(status().isNoContent());
	}

	@Test
	void pais_sinNombre_devuelve400() throws Exception {
		postJson("/api/paises", paisJson(" "))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.nombre").exists());
	}

	@Test
	void paisInexistente_devuelve404() throws Exception {
		get("/api/paises/999999").andExpect(status().isNotFound());
		putJson("/api/paises/999999", paisJson("Inexistente " + siguiente())).andExpect(status().isNotFound());
		delete("/api/paises/999999").andExpect(status().isNotFound());
	}
}
