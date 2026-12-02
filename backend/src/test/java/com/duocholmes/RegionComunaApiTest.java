package com.duocholmes;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RegionComunaApiTest extends ApiTestBase {

	private static String regionJson(String nombre) {
		return """
				{"nombre":"%s"}
				""".formatted(nombre);
	}

	private static String comunaJson(String nombre, long regionId) {
		return """
				{"nombre":"%s","region":{"id":%d}}
				""".formatted(nombre, regionId);
	}

	private long crearRegion() throws Exception {
		return idDe(postJson("/api/regiones", regionJson("Región de prueba " + siguiente()))
				.andExpect(status().isCreated()).andReturn());
	}

	private long crearComuna(long regionId) throws Exception {
		return idDe(postJson("/api/comunas", comunaJson("Comuna de prueba " + siguiente(), regionId))
				.andExpect(status().isCreated()).andReturn());
	}

	@Test
	void crearObtenerActualizarYEliminarRegion() throws Exception {
		int n = siguiente();
		long id = idCreado(postJson("/api/regiones", regionJson(" Región de prueba " + n + " "))
				.andExpect(jsonPath("$.nombre").value("Región de prueba " + n))
				.andExpect(jsonPath("$.comunas").doesNotExist()), "/api/regiones");

		get("/api/regiones/" + id)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Región de prueba " + n));
		get("/api/regiones/" + id + "/comunas")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		putJson("/api/regiones/" + id, regionJson("Región editada " + n))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value((int) id))
				.andExpect(jsonPath("$.nombre").value("Región editada " + n));

		delete("/api/regiones/" + id).andExpect(status().isNoContent());
		get("/api/regiones/" + id).andExpect(status().isNotFound());
	}

	@Test
	void crearOActualizarRegion_conNombreRepetido_devuelve409() throws Exception {
		postJson("/api/regiones", regionJson("VALPARAÍSO"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("Ya existe")));

		long id = crearRegion();
		putJson("/api/regiones/" + id, regionJson("maule")).andExpect(status().isConflict());
		delete("/api/regiones/" + id).andExpect(status().isNoContent());
	}

	@Test
	void eliminarRegion_conComunas_devuelve409() throws Exception {
		delete("/api/regiones/1")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("tiene comunas")));
		get("/api/regiones/1/comunas").andExpect(jsonPath("$", hasSize(4)));
	}

	@Test
	void regionInexistenteOInvalida_devuelve404O400() throws Exception {
		get("/api/regiones/999999").andExpect(status().isNotFound());
		putJson("/api/regiones/999999", regionJson("Inexistente " + siguiente())).andExpect(status().isNotFound());
		delete("/api/regiones/999999").andExpect(status().isNotFound());
		postJson("/api/regiones", regionJson(""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.nombre").exists());
	}

	@Test
	void crearObtenerActualizarYEliminarComuna() throws Exception {
		long region = crearRegion();
		long otraRegion = crearRegion();
		int n = siguiente();

		long id = idCreado(postJson("/api/comunas", comunaJson(" Comuna de prueba " + n + " ", region))
				.andExpect(jsonPath("$.nombre").value("Comuna de prueba " + n))
				.andExpect(jsonPath("$.region.id").value((int) region)), "/api/comunas");

		get("/api/comunas/" + id)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Comuna de prueba " + n));
		get("/api/regiones/" + region + "/comunas")
				.andExpect(jsonPath("$[*].id", contains((int) id)));
		get("/api/comunas").andExpect(jsonPath("$[*].id", hasItem((int) id)));

		putJson("/api/comunas/" + id, comunaJson("Comuna movida " + n, otraRegion))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Comuna movida " + n))
				.andExpect(jsonPath("$.region.id").value((int) otraRegion));
		get("/api/regiones/" + region + "/comunas").andExpect(jsonPath("$", hasSize(0)));

		delete("/api/comunas/" + id).andExpect(status().isNoContent());
		get("/api/comunas/" + id).andExpect(status().isNotFound());
		delete("/api/regiones/" + region).andExpect(status().isNoContent());
		delete("/api/regiones/" + otraRegion).andExpect(status().isNoContent());
	}

	@Test
	void crearOActualizarComuna_repetidaEnLaMismaRegion_devuelve409() throws Exception {
		postJson("/api/comunas", comunaJson("ARICA", 1))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("Ya existe")));

		long region = crearRegion();
		long comuna = crearComuna(region);
		putJson("/api/comunas/" + comuna, comunaJson("putre", 1)).andExpect(status().isConflict());
		long arica = idDe(postJson("/api/comunas", comunaJson("Arica", region))
				.andExpect(status().isCreated()).andReturn());

		delete("/api/comunas/" + arica).andExpect(status().isNoContent());
		delete("/api/comunas/" + comuna).andExpect(status().isNoContent());
		delete("/api/regiones/" + region).andExpect(status().isNoContent());
	}

	@Test
	void eliminarComuna_conUsuarios_devuelve409() throws Exception {
		long region = crearRegion();
		long comuna = crearComuna(region);
		long usuario = idDe(postJson("/api/usuarios", usuarioJson(nuevoRun(), nuevoCorreo(), "clave123", "cliente", comuna))
				.andExpect(status().isCreated()).andReturn());

		delete("/api/comunas/" + comuna)
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString("tiene usuarios")));
		delete("/api/regiones/" + region).andExpect(status().isConflict());

		delete("/api/usuarios/" + usuario).andExpect(status().isNoContent());
		delete("/api/comunas/" + comuna).andExpect(status().isNoContent());
		delete("/api/regiones/" + region).andExpect(status().isNoContent());
	}

	@Test
	void comunaInexistenteOInvalida_devuelve404O400() throws Exception {
		get("/api/comunas/999999").andExpect(status().isNotFound());
		putJson("/api/comunas/999999", comunaJson("Inexistente", 1)).andExpect(status().isNotFound());
		delete("/api/comunas/999999").andExpect(status().isNotFound());
		postJson("/api/comunas", comunaJson("Comuna sin región", 999999)).andExpect(status().isNotFound());
		postJson("/api/comunas", """
				{"nombre":""}
				""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.nombre").exists())
				.andExpect(jsonPath("$.errores.region").exists());
	}
}
