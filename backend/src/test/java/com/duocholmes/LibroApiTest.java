package com.duocholmes;

import org.junit.jupiter.api.Test;

import java.time.Year;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LibroApiTest extends ApiTestBase {

	private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 1, 2, 3, 4};

	@Test
	void crearLibro_devuelve201ConCategoriaPaisIdiomaYAltPorDefecto() throws Exception {
		String codigo = nuevoCodigo();
		postJson("/api/libros", libroJson(codigo.toLowerCase(), "Estudio en gris", primeraCategoria(), true))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.codigo").value(codigo))
				.andExpect(jsonPath("$.categoria.codigo").value("narrativa-chilena"))
				.andExpect(jsonPath("$.categoria.nombre").value("Narrativa chilena"))
				.andExpect(jsonPath("$.pais.nombre").value("Alemania"))
				.andExpect(jsonPath("$.idioma.nombre").value("Español"))
				.andExpect(jsonPath("$.autor").value("Autor de Prueba"))
				.andExpect(jsonPath("$.anioPublicacion").value(2001))
				.andExpect(jsonPath("$.alt").value("Estudio en gris"))
				.andExpect(jsonPath("$.fechaModificacion").exists());
	}

	@Test
	void crearLibro_conDatosInvalidos_devuelve400ConErroresPorCampo() throws Exception {
		postJson("/api/libros", """
				{"codigo":"AB","titulo":"","autor":"","categoria":{"id":%d},"editorial":"","formato":"",
				 "precio":-5,"stock":-1}
				""".formatted(primeraCategoria()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.codigo").exists())
				.andExpect(jsonPath("$.errores.titulo").exists())
				.andExpect(jsonPath("$.errores.autor").exists())
				.andExpect(jsonPath("$.errores.pais").exists())
				.andExpect(jsonPath("$.errores.idioma").exists())
				.andExpect(jsonPath("$.errores.editorial").exists())
				.andExpect(jsonPath("$.errores.formato").exists())
				.andExpect(jsonPath("$.errores.precio").exists())
				.andExpect(jsonPath("$.errores.stock").exists());
	}

	@Test
	void crearLibro_conAnioFuturo_devuelve400() throws Exception {
		postJson("/api/libros", libroJson(nuevoCodigo(), "Del futuro", "Autor de Prueba", primeraCategoria(),
				primerPais(), primerIdioma(), Year.now().getValue() + 1, true))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value(containsString("año")));
	}

	@Test
	void crearLibro_conCodigoRepetido_devuelve409() throws Exception {
		String codigo = nuevoCodigo();
		postJson("/api/libros", libroJson(codigo, "Uno", primeraCategoria(), true)).andExpect(status().isCreated());
		postJson("/api/libros", libroJson(codigo.toLowerCase(), "Dos", primeraCategoria(), true))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.mensaje").value(containsString(codigo)));
	}

	@Test
	void crearLibro_conCategoriaInexistente_devuelve404() throws Exception {
		postJson("/api/libros", libroJson(nuevoCodigo(), "Sin categoría", 999999, true))
				.andExpect(status().isNotFound());
	}

	@Test
	void crearLibro_conPaisOIdiomaInexistente_devuelve404() throws Exception {
		postJson("/api/libros", libroJson(nuevoCodigo(), "Sin país", "Autor de Prueba", primeraCategoria(),
				999999, primerIdioma(), 2001, true))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje").value(containsString("País")));
		postJson("/api/libros", libroJson(nuevoCodigo(), "Sin idioma", "Autor de Prueba", primeraCategoria(),
				primerPais(), 999999, 2001, true))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje").value(containsString("Idioma")));
	}

	@Test
	void listarPublicados_noIncluyeBorradores() throws Exception {
		long publicado = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "Visible", primeraCategoria(), true)).andReturn());
		long borrador = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "Oculto", primeraCategoria(), false)).andReturn());

		get("/api/libros?publicado=true")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", hasItem((int) publicado)))
				.andExpect(jsonPath("$[*].id", not(hasItem((int) borrador))));

		get("/api/libros")
				.andExpect(jsonPath("$[*].id", hasItems((int) publicado, (int) borrador)));
	}

	@Test
	void buscarLibros_porPaisEIdioma_devuelveSoloLosQueCoinciden() throws Exception {
		long ultimoPais = idEn(get("/api/paises").andReturn(), "$[-1].id");
		long ultimoIdioma = idEn(get("/api/idiomas").andReturn(), "$[-1].id");
		long buscado = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "Buscado", "Autor de Prueba",
				primeraCategoria(), ultimoPais, ultimoIdioma, 1990, true)).andReturn());
		long otro = crearLibro();

		get("/api/libros?pais=" + ultimoPais)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", hasItem((int) buscado)))
				.andExpect(jsonPath("$[*].id", not(hasItem((int) otro))))
				.andExpect(jsonPath("$[*].pais.id", everyItem(is((int) ultimoPais))));

		get("/api/libros?idioma=" + ultimoIdioma)
				.andExpect(jsonPath("$[*].id", hasItem((int) buscado)))
				.andExpect(jsonPath("$[*].idioma.id", everyItem(is((int) ultimoIdioma))));

		get("/api/libros?pais=" + ultimoPais + "&idioma=" + primerIdioma())
				.andExpect(jsonPath("$[*].id", not(hasItem((int) buscado))));
	}

	@Test
	void buscarLibros_porCategoria_devuelveSoloEsaCategoria() throws Exception {
		long poesia = idEn(get("/api/categorias").andReturn(), "$[3].id");
		long poema = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "Poemas de prueba", poesia, true)).andReturn());
		long otro = crearLibro();

		get("/api/libros?categoria=poesia")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", hasItem((int) poema)))
				.andExpect(jsonPath("$[*].id", not(hasItem((int) otro))))
				.andExpect(jsonPath("$[*].categoria.codigo", everyItem(is("poesia"))));
	}

	@Test
	void buscarLibros_porAutor_ignoraMayusculas() throws Exception {
		String autor = "Autora Única " + siguiente();
		long suyo = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "De la autora", autor,
				primeraCategoria(), primerPais(), primerIdioma(), 2010, true)).andReturn());
		crearLibro();

		get("/api/libros?autor=" + autor.toUpperCase())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", contains((int) suyo)))
				.andExpect(jsonPath("$[0].autor").value(autor));
	}

	@Test
	void buscarLibros_porTexto_buscaEnTituloYAutor() throws Exception {
		String marca = "Pista" + siguiente();
		long porTitulo = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "La " + marca + " perdida", primeraCategoria(), true)).andReturn());
		long porAutor = idDe(postJson("/api/libros", libroJson(nuevoCodigo(), "Otro título", "Detective " + marca,
				primeraCategoria(), primerPais(), primerIdioma(), 2015, true)).andReturn());
		long otro = crearLibro();

		get("/api/libros?q=" + marca.toLowerCase())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", containsInAnyOrder((int) porTitulo, (int) porAutor)))
				.andExpect(jsonPath("$[*].id", not(hasItem((int) otro))));

		get("/api/libros?q= &autor=")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].id", hasItems((int) porTitulo, (int) porAutor, (int) otro)));
	}

	@Test
	void listarAutores_devuelveAutoresSinRepetirYFiltraBorradores() throws Exception {
		String visible = "Autor Visible " + siguiente();
		String oculto = "Autor Oculto " + siguiente();
		postJson("/api/libros", libroJson(nuevoCodigo(), "Uno", visible, primeraCategoria(), primerPais(), primerIdioma(), 2000, true));
		postJson("/api/libros", libroJson(nuevoCodigo(), "Dos", visible, primeraCategoria(), primerPais(), primerIdioma(), 2001, true));
		postJson("/api/libros", libroJson(nuevoCodigo(), "Tres", oculto, primeraCategoria(), primerPais(), primerIdioma(), 2002, false));

		get("/api/libros/autores?publicado=true")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@ == '" + visible + "')]", hasSize(1)))
				.andExpect(jsonPath("$", not(hasItem(oculto))));

		get("/api/libros/autores")
				.andExpect(jsonPath("$", hasItems(visible, oculto)));
	}

	@Test
	void actualizarLibro_reemplazaLosDatos() throws Exception {
		long id = crearLibro();
		String codigo = nuevoCodigo();
		long ultimoPais = idEn(get("/api/paises").andReturn(), "$[-1].id");
		putJson("/api/libros/" + id, libroJson(codigo, "Título editado", "Autor Editado", primeraCategoria(),
				ultimoPais, primerIdioma(), 1999, false))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id));

		get("/api/libros/" + id)
				.andExpect(jsonPath("$.codigo").value(codigo))
				.andExpect(jsonPath("$.titulo").value("Título editado"))
				.andExpect(jsonPath("$.autor").value("Autor Editado"))
				.andExpect(jsonPath("$.pais.id").value(ultimoPais))
				.andExpect(jsonPath("$.anioPublicacion").value(1999))
				.andExpect(jsonPath("$.publicado").value(false));
	}

	@Test
	void actualizarLibro_conCodigoDeOtro_devuelve409() throws Exception {
		String ajeno = nuevoCodigo();
		postJson("/api/libros", libroJson(ajeno, "Ajeno", primeraCategoria(), true)).andExpect(status().isCreated());
		long id = crearLibro();
		putJson("/api/libros/" + id, libroJson(ajeno, "Mío", primeraCategoria(), true))
				.andExpect(status().isConflict());
	}

	@Test
	void eliminarLibro_devuelve204YDejaDeExistir() throws Exception {
		long id = crearLibro();
		delete("/api/libros/" + id).andExpect(status().isNoContent());
		get("/api/libros/" + id).andExpect(status().isNotFound());
	}

	@Test
	void obtenerLibro_conIdNoNumerico_devuelve400() throws Exception {
		get("/api/libros/abc").andExpect(status().isBadRequest());
	}

	@Test
	void subirImagen_devuelveElLibroConLaUrlDeSuImagen() throws Exception {
		long id = crearLibro();
		subirImagen(id, "image/png", PNG)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.imagen").value(startsWith("/api/libros/" + id + "/imagen")));
	}

	@Test
	void obtenerImagen_devuelveLosMismosBytesConSuTipo() throws Exception {
		long id = crearLibro();
		subirImagen(id, "image/png", PNG).andExpect(status().isOk());

		get("/api/libros/" + id + "/imagen")
				.andExpect(status().isOk())
				.andExpect(content().contentType("image/png"))
				.andExpect(content().bytes(PNG));
	}

	@Test
	void obtenerImagen_deLibroSinImagen_devuelve404() throws Exception {
		long id = crearLibro();
		get("/api/libros/" + id + "/imagen").andExpect(status().isNotFound());
	}

	@Test
	void subirImagen_conArchivoQueNoEsImagen_devuelve400() throws Exception {
		long id = crearLibro();
		subirImagen(id, "text/plain", "hola".getBytes())
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje").value(containsString("JPG")));
	}

	@Test
	void subirImagen_aLibroInexistente_devuelve404() throws Exception {
		subirImagen(999999, "image/png", PNG).andExpect(status().isNotFound());
	}

	@Test
	void crearLibro_ignoraLaRutaDeImagenEnviadaEnElJson() throws Exception {
		postJson("/api/libros", libroJson(nuevoCodigo(), "Sin portada", primeraCategoria(), true))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.imagen").value(nullValue()));
	}

	@Test
	void actualizarLibro_conservaLaImagenSubida() throws Exception {
		long id = crearLibro();
		subirImagen(id, "image/png", PNG).andExpect(status().isOk());

		putJson("/api/libros/" + id, libroJson(nuevoCodigo(), "Editado", primeraCategoria(), true))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.imagen").value(startsWith("/api/libros/" + id + "/imagen")));
	}

	@Test
	void eliminarImagen_dejaElLibroSinImagen() throws Exception {
		long id = crearLibro();
		subirImagen(id, "image/png", PNG).andExpect(status().isOk());

		delete("/api/libros/" + id + "/imagen").andExpect(status().isNoContent());

		get("/api/libros/" + id).andExpect(jsonPath("$.imagen").value(nullValue()));
		get("/api/libros/" + id + "/imagen").andExpect(status().isNotFound());
	}

	@Test
	void eliminarLibro_conImagen_devuelve204() throws Exception {
		long id = crearLibro();
		subirImagen(id, "image/png", PNG).andExpect(status().isOk());

		delete("/api/libros/" + id).andExpect(status().isNoContent());
		get("/api/libros/" + id).andExpect(status().isNotFound());
	}
}
