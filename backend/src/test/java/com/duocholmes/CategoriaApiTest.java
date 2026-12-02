package com.duocholmes;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CategoriaApiTest extends ApiTestBase {

	private static String categoriaJson(String codigo, String nombre) {
		return """
				{"codigo":"%s","nombre":"%s"}
				""".formatted(codigo, nombre);
	}

	private long crearCategoria() throws Exception {
		int n = siguiente();
		return idDe(postJson("/api/categorias", categoriaJson("prueba-" + n, "Categoría de prueba " + n))
				.andExpect(status().isCreated()).andReturn());
	}

	@Test
	void crearObtenerActualizarYEliminarCategoria() throws Exception {
		int n = siguiente();
		long id = idCreado(postJson("/api/categorias", categoriaJson("Novela-Grafica-" + n, "  Novela gráfica " + n + " "))
				.andExpect(jsonPath("$.codigo").value("novela-grafica-" + n))
				.andExpect(jsonPath("$.nombre").value("Novela gráfica " + n)), "/api/categorias");

		get("/api/categorias/" + id)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.codigo").value("novela-grafica-" + n));

		putJson("/api/categorias/" + id, categoriaJson("comic-" + n, "Cómic " + n))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value((int) id))
				.andExpect(jsonPath("$.codigo").value("comic-" + n))
				.andExpect(jsonPath("$.nombre").value("Cómic " + n));

		delete("/api/categorias/" + id).andExpect(status().isNoContent());
		get("/api/categorias/" + id).andExpect(status().isNotFound());
	}

	@Test
	void crearOActualizarCategoria_conCodigoONombreRepetido_devuelve409() throws Exception {
		postJson("/api/categorias", categoriaJson("POESIA", "Otra poesía"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("poesia")));
		postJson("/api/categorias", categoriaJson("otra-" + siguiente(), "NARRATIVA CHILENA"))
				.andExpect(status().isConflict());

		long id = crearCategoria();
		putJson("/api/categorias/" + id, categoriaJson("Misterio", "Algo distinto " + siguiente()))
				.andExpect(status().isConflict());
		delete("/api/categorias/" + id).andExpect(status().isNoContent());
	}

	@Test
	void eliminarCategoria_conLibros_devuelve409() throws Exception {
		long categoria = crearCategoria();
		long libro = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "Libro de la categoría", categoria, true))
				.andExpect(status().isCreated()).andReturn());

		delete("/api/categorias/" + categoria)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("tiene libros")));

		delete("/api/libros/" + libro).andExpect(status().isNoContent());
		delete("/api/categorias/" + categoria).andExpect(status().isNoContent());
	}

	@Test
	void categoria_conDatosInvalidos_devuelve400() throws Exception {
		postJson("/api/categorias", categoriaJson("con espacios", ""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.codigo").exists())
				.andExpect(jsonPath("$.errores.nombre").exists());
	}

	@Test
	void categoriaInexistente_devuelve404() throws Exception {
		get("/api/categorias/999999").andExpect(status().isNotFound());
		putJson("/api/categorias/999999", categoriaJson("x-" + siguiente(), "X")).andExpect(status().isNotFound());
		delete("/api/categorias/999999").andExpect(status().isNotFound());
	}
}
