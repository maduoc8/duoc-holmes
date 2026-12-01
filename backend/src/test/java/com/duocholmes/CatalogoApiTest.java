package com.duocholmes;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CatalogoApiTest extends ApiTestBase {

	@Test
	void listarCategorias_devuelveLasSeisCategorias() throws Exception {
		get("/api/categorias")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(6))
				.andExpect(jsonPath("$[*].codigo", contains("narrativa-chilena", "narrativa-latinoamericana", "clasicos",
						"poesia", "misterio", "infantil")))
				.andExpect(jsonPath("$[3].nombre").value("Poesía"))
				.andExpect(jsonPath("$[0].libros").doesNotExist());
	}

	@Test
	void listarPaises_devuelveLos17OrdenadosPorNombre() throws Exception {
		get("/api/paises")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(17))
				.andExpect(jsonPath("$[0].nombre").value("Alemania"))
				.andExpect(jsonPath("$[*].nombre", hasItems("Chile", "Japón", "Reino Unido")))
				.andExpect(jsonPath("$[16].nombre").value("Uruguay"));
	}

	@Test
	void listarIdiomas_devuelveLosCuatroOrdenadosPorNombre() throws Exception {
		get("/api/idiomas")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].nombre", contains("Español", "Francés", "Inglés", "Portugués")));
	}

	@Test
	void listarRegiones_devuelveLas16DeNorteASur() throws Exception {
		get("/api/regiones")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(16))
				.andExpect(jsonPath("$[0].nombre").value("Arica y Parinacota"))
				.andExpect(jsonPath("$[15].nombre").value("Magallanes y de la Antártica Chilena"))
				.andExpect(jsonPath("$[0].comunas").doesNotExist());
	}

	@Test
	void comunasDeUnaRegion_devuelveSoloLasSuyas() throws Exception {
		get("/api/regiones/1/comunas")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].nombre", contains("Arica", "Camarones", "General Lagos", "Putre")))
				.andExpect(jsonPath("$[0].region.nombre").value("Arica y Parinacota"));
	}

	@Test
	void comunasDeRegionInexistente_devuelve404() throws Exception {
		get("/api/regiones/999999/comunas")
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje").value(containsString("999999")));
	}

	@Test
	void tienda_devuelveLosDatosDeLaLibreria() throws Exception {
		get("/api/tienda")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Duoc Holmes"))
				.andExpect(jsonPath("$.direccion").value(containsString("Baker 221B")))
				.andExpect(jsonPath("$.correo").exists())
				.andExpect(jsonPath("$.telefono").exists())
				.andExpect(jsonPath("$.horario").value(startsWith("Atención")))
				.andExpect(jsonPath("$.costoDespacho").value(2990));
	}

	@Test
	void tiposDeUsuario_devuelveLosTresConSusPermisos() throws Exception {
		get("/api/tipos-usuario")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].codigo", contains("administrador", "vendedor", "cliente")))
				.andExpect(jsonPath("$[0].permisos[0].modulo").value("Libros"))
				.andExpect(jsonPath("$[0].permisos[0].eliminar").value(true))
				.andExpect(jsonPath("$[1].permisos[0].ver").value(true))
				.andExpect(jsonPath("$[1].permisos[0].crear").value(false));
	}

	@Test
	void blogs_enPerfilDePruebaNoHayEntradas() throws Exception {
		get("/api/blogs")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void blogInexistente_devuelve404() throws Exception {
		get("/api/blogs/999999")
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje").value(containsString("999999")));
	}
}
