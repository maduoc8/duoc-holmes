package com.duocholmes.config;

import com.duocholmes.entity.Blog;
import com.duocholmes.entity.BloqueBlog;
import com.duocholmes.entity.Categoria;
import com.duocholmes.entity.Comuna;
import com.duocholmes.entity.Idioma;
import com.duocholmes.entity.Libro;
import com.duocholmes.entity.Pais;
import com.duocholmes.entity.Usuario;
import com.duocholmes.repository.BlogRepository;
import com.duocholmes.repository.CategoriaRepository;
import com.duocholmes.repository.ComunaRepository;
import com.duocholmes.repository.IdiomaRepository;
import com.duocholmes.repository.ImagenLibroRepository;
import com.duocholmes.repository.LibroRepository;
import com.duocholmes.repository.PaisRepository;
import com.duocholmes.repository.UsuarioRepository;
import com.duocholmes.service.LibroService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
@Profile("!test")
public class DataLoader {

	static final String CLAVE_ADMIN = "admin123";
	static final String CLAVE_DEMO = "clave123";

	@Bean
	@Order(2)
	CommandLineRunner cargarDatosDeEjemplo(CategoriaRepository categorias, PaisRepository paises, IdiomaRepository idiomas,
			LibroRepository libros, BlogRepository blogs, UsuarioRepository usuarios, ComunaRepository comunas,
			PasswordEncoder encoder) {
		return args -> {
			if (libros.count() == 0) {
				cargarLibros(categorias.findAll(), paises.findAll(), idiomas.findAll(), libros);
			}
			if (blogs.count() == 0) {
				cargarBlogs(libros.findAll(), blogs);
			}
			if (usuarios.count() > 0) {
				return;
			}
			String clave = encoder.encode(CLAVE_DEMO);
			usuarios.save(usuario("123456785", "Administrador", "Duoc Holmes", "admin@duoc.cl", "administrador",
					comuna(comunas, "Santiago", "Metropolitana de Santiago"), "Calle Baker 221B", null,
					LocalDateTime.of(2024, 3, 1, 0, 0), null, encoder.encode(CLAVE_ADMIN)));
			usuarios.save(usuario("19011029K", "Camila", "Rojas Fuentes", "camila.rojas@duoc.cl", "administrador",
					comuna(comunas, "Santiago", "Metropolitana de Santiago"), "Moneda 970, oficina 415", LocalDate.of(1996, 4, 18),
					LocalDateTime.of(2024, 3, 11, 0, 0), LocalDateTime.of(2026, 9, 4, 8, 12), clave));
			usuarios.save(usuario("152348762", "Diego", "Pérez Soto", "diego.perez@profesor.duoc.cl", "vendedor",
					comuna(comunas, "Providencia", "Metropolitana de Santiago"), "Av. Providencia 1650, depto 82", LocalDate.of(1988, 11, 2),
					LocalDateTime.of(2024, 5, 20, 0, 0), LocalDateTime.of(2026, 9, 3, 17, 45), clave));
			usuarios.save(usuario("20887435", "Valentina", "Muñoz Araya", "vale.munoz@gmail.com", "cliente",
					comuna(comunas, "Viña del Mar", "Valparaíso"), "Calle Valparaíso 455", LocalDate.of(2001, 7, 9),
					LocalDateTime.of(2025, 1, 14, 0, 0), LocalDateTime.of(2026, 8, 30, 21, 10), clave));
			usuarios.save(usuario("17654322", "Matías", "González Lillo", "matias.gonzalez@duoc.cl", "cliente",
					comuna(comunas, "Maipú", "Metropolitana de Santiago"), "Av. Pajaritos 2280", LocalDate.of(1991, 2, 25),
					LocalDateTime.of(2024, 9, 2, 0, 0), LocalDateTime.of(2026, 9, 1, 12, 3), clave));
			usuarios.save(usuario("21334553", "Antonia", "Silva Bravo", "antonia.silva@gmail.com", "cliente",
					comuna(comunas, "Temuco", "La Araucanía"), "Av. Alemania 0671", LocalDate.of(2003, 5, 30),
					LocalDateTime.of(2025, 3, 8, 0, 0), LocalDateTime.of(2026, 8, 27, 9, 40), clave));
			usuarios.save(usuario("1699877K", "Ignacio", "Cortés Vera", "ignacio.cortes@duoc.cl", "vendedor",
					comuna(comunas, "Chillán", "Ñuble"), "Arauco 540", LocalDate.of(1987, 10, 14),
					LocalDateTime.of(2024, 6, 17, 0, 0), LocalDateTime.of(2026, 9, 4, 7, 55), clave));
			usuarios.save(usuario("18445123", "Fernanda", "Torres Riquelme", "fernanda.torres@gmail.com", "cliente",
					comuna(comunas, "Talca", "Maule"), "1 Sur 1120", LocalDate.of(1993, 12, 1),
					LocalDateTime.of(2025, 2, 22, 0, 0), LocalDateTime.of(2026, 8, 25, 19, 20), clave));
			usuarios.save(usuario("14229809", "Rodrigo", "Herrera Pinto", "rodrigo.herrera@profesor.duoc.cl", "administrador",
					comuna(comunas, "Ñuñoa", "Metropolitana de Santiago"), "Irarrázaval 3450, depto 1203", LocalDate.of(1980, 8, 19),
					LocalDateTime.of(2024, 3, 11, 0, 0), LocalDateTime.of(2026, 9, 2, 10, 35), clave));
			usuarios.save(usuario("22110985", "Josefa", "Navarro Díaz", "josefa.navarro@gmail.com", "cliente",
					comuna(comunas, "Valparaíso", "Valparaíso"), "Lautaro Rosas 380, Cerro Alegre", LocalDate.of(2004, 3, 16),
					LocalDateTime.of(2025, 6, 30, 0, 0), LocalDateTime.of(2026, 8, 29, 15, 5), clave));
			usuarios.save(usuario("19776557", "Tomás", "Espinoza Reyes", "tomas.espinoza@duoc.cl", "cliente",
					comuna(comunas, "Puente Alto", "Metropolitana de Santiago"), "Av. Concha y Toro 1890", LocalDate.of(1997, 9, 23),
					LocalDateTime.of(2024, 11, 5, 0, 0), LocalDateTime.of(2026, 9, 3, 22, 18), clave));
		};
	}

	/**
	 * Carga las portadas de los libros de ejemplo desde src/main/resources/portadas/{codigo}.jpg
	 * usando el mismo servicio que el endpoint POST /api/libros/{id}/imagen.
	 * Solo corre si la tabla imagenes_libro está vacía, para no pisar portadas cambiadas o quitadas desde el admin.
	 */
	@Bean
	@Order(3)
	CommandLineRunner cargarPortadasDeEjemplo(LibroRepository libros, ImagenLibroRepository imagenes, LibroService libroService) {
		return args -> {
			if (imagenes.count() > 0) {
				return;
			}
			for (Libro libro : libros.findAll()) {
				ClassPathResource recurso = new ClassPathResource("portadas/" + libro.getCodigo() + ".jpg");
				if (libro.getImagen() != null || !recurso.exists()) {
					continue;
				}
				try (InputStream entrada = recurso.getInputStream()) {
					libroService.guardarImagen(libro.getId(), entrada.readAllBytes(), "image/jpeg");
				}
			}
		};
	}

	private static void cargarLibros(List<Categoria> categorias, List<Pais> paises, List<Idioma> idiomas, LibroRepository libros) {
		Categoria chilena = categoria(categorias, "narrativa-chilena");
		Categoria latinoamericana = categoria(categorias, "narrativa-latinoamericana");
		Categoria clasicos = categoria(categorias, "clasicos");
		Categoria poesia = categoria(categorias, "poesia");
		Categoria misterio = categoria(categorias, "misterio");
		Categoria infantil = categoria(categorias, "infantil");

		Pais alemania = pais(paises, "Alemania");
		Pais argentina = pais(paises, "Argentina");
		Pais brasil = pais(paises, "Brasil");
		Pais chile = pais(paises, "Chile");
		Pais colombia = pais(paises, "Colombia");
		Pais espana = pais(paises, "España");
		Pais estadosUnidos = pais(paises, "Estados Unidos");
		Pais francia = pais(paises, "Francia");
		Pais italia = pais(paises, "Italia");
		Pais mexico = pais(paises, "México");
		Pais peru = pais(paises, "Perú");
		Pais reinoUnido = pais(paises, "Reino Unido");
		Pais republicaCheca = pais(paises, "República Checa");
		Pais rusia = pais(paises, "Rusia");
		Pais suecia = pais(paises, "Suecia");
		Pais uruguay = pais(paises, "Uruguay");

		Idioma espanol = idioma(idiomas, "Español");
		Idioma frances = idioma(idiomas, "Francés");
		Idioma ingles = idioma(idiomas, "Inglés");
		Idioma portugues = idioma(idiomas, "Portugués");

		libros.saveAll(List.of(
				libro("NCH-001", "Martín Rivas", "Alberto Blest Gana", chilena, chile, espanol, "Zig-Zag", 1862, "Tapa blanda", 9990, 30, 8,
						"Novela realista sobre Martín Rivas, un joven provinciano que llega a Santiago a vivir con la familia Encina y se enamora de Leonor, retratando la sociedad chilena del siglo XIX.", false),
				libro("NCH-002", "La casa de los espíritus", "Isabel Allende", chilena, chile, espanol, "Sudamericana", 1982, "Tapa blanda", 18990, 25, 6,
						"Primera novela de Isabel Allende: la saga de la familia Trueba a lo largo de varias generaciones, con Clara, Esteban y sus descendientes, en un país que recuerda a Chile.", true),
				libro("NCH-003", "Los detectives salvajes", "Roberto Bolaño", chilena, chile, espanol, "Anagrama", 1998, "Tapa blanda", 22990, 14, 5,
						"Arturo Belano y Ulises Lima, poetas real visceralistas, recorren México y el mundo tras la pista de la escritora Cesárea Tinajero. Ganó el Premio Rómulo Gallegos.", true),
				libro("NCH-004", "2666", "Roberto Bolaño", chilena, chile, espanol, "Anagrama", 2004, "Tapa dura", 32990, 4, 5,
						"Novela póstuma de Roberto Bolaño, dividida en cinco partes que convergen en Santa Teresa, una ciudad ficticia del norte de México marcada por una serie de crímenes contra mujeres.", false),
				libro("NCH-005", "El obsceno pájaro de la noche", "José Donoso", chilena, chile, espanol, "Alfaguara", 1970, "Tapa blanda", 19990, 9, 4,
						"Narrada por el Mudito, sirviente de una casa de ejercicios espirituales, la novela mezcla recuerdos, delirios y la historia de la familia Azcoitía.", false),
				libro("NCH-006", "Coronación", "José Donoso", chilena, chile, espanol, "Alfaguara", 1957, "Bolsillo", 10990, 16, 5,
						"Primera novela de José Donoso: la decadencia de Andrés Ábalos y de su anciana abuela, misiá Elisa Grey, en una casona de la clase alta santiaguina.", false),
				libro("NCH-007", "La reina Isabel cantaba rancheras", "Hernán Rivera Letelier", chilena, chile, espanol, "Planeta", 1994, "Tapa blanda", 14990, 20, 6,
						"Primera novela de Hernán Rivera Letelier, ambientada en una oficina salitrera del norte de Chile y centrada en la muerte de la Reina Isabel, una prostituta querida por los pampinos.", false),
				libro("NCH-008", "Hijo de ladrón", "Manuel Rojas", chilena, chile, espanol, "Zig-Zag", 1951, "Tapa blanda", 11990, 18, 5,
						"Aniceto Hevia, hijo de un ladrón, recorre Argentina y Chile tras la detención de su padre. Es la primera parte de una tetralogía de Manuel Rojas.", false),
				libro("NCH-009", "La última niebla", "María Luisa Bombal", chilena, chile, espanol, "Editorial Universitaria", 1935, "Bolsillo", 8990, 22, 6,
						"Novela breve sobre una mujer atrapada en un matrimonio sin amor que encuentra refugio en el recuerdo de un encuentro con un amante en medio de la niebla.", false),
				libro("NCH-010", "Sub terra", "Baldomero Lillo", chilena, chile, espanol, "Zig-Zag", 1904, "Bolsillo", 7990, 35, 10,
						"Cuentos que retratan la dura vida de los mineros del carbón de Lota a comienzos del siglo XX. Incluye relatos como «La compuerta número 12».", false),
				libro("NCH-011", "Bonsái", "Alejandro Zambra", chilena, chile, espanol, "Anagrama", 2006, "Bolsillo", 12990, 12, 4,
						"Novela breve sobre Julio y Emilia, dos estudiantes que comparten lecturas y una relación amorosa. Fue llevada al cine en 2011.", false),
				libro("NCH-012", "Formas de volver a casa", "Alejandro Zambra", chilena, chile, espanol, "Anagrama", 2011, "Tapa blanda", 16990, 10, 4,
						"Alterna la historia de un niño que crece en Maipú durante la dictadura con la del escritor que, años después, intenta contarla.", false),
				libro("NCH-013", "Ardiente paciencia", "Antonio Skármeta", chilena, chile, espanol, "Debolsillo", 1985, "Bolsillo", 9990, 19, 5,
						"Mario Jiménez, un joven cartero de Isla Negra, se hace amigo de Pablo Neruda. La novela inspiró la película «Il postino».", false),
				libro("NCH-014", "Tengo miedo torero", "Pedro Lemebel", chilena, chile, espanol, "Seix Barral", 2001, "Tapa blanda", 15990, 13, 5,
						"Única novela de Pedro Lemebel: la historia de amor entre la Loca del Frente y Carlos, un joven involucrado en el atentado contra Pinochet de 1986.", false),
				libro("NCH-015", "Mi país inventado", "Isabel Allende", chilena, chile, espanol, "Sudamericana", 2003, "Tapa blanda", 14990, 11, 4,
						"Libro de memorias en que Isabel Allende recorre sus recuerdos de Chile, de su familia y la nostalgia de quien vive lejos de su país.", false),

				libro("NLA-001", "Cien años de soledad", "Gabriel García Márquez", latinoamericana, colombia, espanol, "Sudamericana", 1967, "Tapa dura", 24990, 28, 8,
						"La historia de siete generaciones de la familia Buendía en el pueblo de Macondo, obra cumbre del realismo mágico.", true),
				libro("NLA-002", "El amor en los tiempos del cólera", "Gabriel García Márquez", latinoamericana, colombia, espanol, "Debolsillo", 1985, "Bolsillo", 13990, 17, 5,
						"Florentino Ariza espera más de cincuenta años para volver a declarar su amor a Fermina Daza, en una ciudad del Caribe colombiano.", false),
				libro("NLA-003", "Crónica de una muerte anunciada", "Gabriel García Márquez", latinoamericana, colombia, espanol, "Debolsillo", 1981, "Bolsillo", 9990, 24, 6,
						"Reconstrucción del asesinato de Santiago Nasar, una muerte que todo el pueblo sabía que iba a ocurrir.", false),
				libro("NLA-004", "Rayuela", "Julio Cortázar", latinoamericana, argentina, espanol, "Alfaguara", 1963, "Tapa blanda", 19990, 12, 4,
						"Novela que puede leerse de corrido o saltando entre capítulos según un tablero de dirección. Sigue a Horacio Oliveira entre París y Buenos Aires.", false),
				libro("NLA-005", "Ficciones", "Jorge Luis Borges", latinoamericana, argentina, espanol, "Debolsillo", 1944, "Bolsillo", 11990, 20, 6,
						"Cuentos como «Tlön, Uqbar, Orbis Tertius», «La biblioteca de Babel» y «El jardín de senderos que se bifurcan».", false),
				libro("NLA-006", "El Aleph", "Jorge Luis Borges", latinoamericana, argentina, espanol, "Debolsillo", 1949, "Bolsillo", 11990, 15, 5,
						"Cuentos con laberintos, espejos e infinitos, entre ellos «El Aleph», «Emma Zunz» y «La casa de Asterión».", false),
				libro("NLA-007", "Pedro Páramo", "Juan Rulfo", latinoamericana, mexico, espanol, "Cátedra", 1955, "Bolsillo", 10990, 21, 6,
						"Juan Preciado viaja a Comala a buscar a su padre, Pedro Páramo, y encuentra un pueblo habitado por murmullos y voces de muertos.", false),
				libro("NLA-008", "La ciudad y los perros", "Mario Vargas Llosa", latinoamericana, peru, espanol, "Alfaguara", 1963, "Tapa blanda", 18990, 9, 4,
						"Primera novela de Vargas Llosa, ambientada en el Colegio Militar Leoncio Prado de Lima, donde un grupo de cadetes enfrenta la violencia y el código de silencio.", false),
				libro("NLA-009", "La tregua", "Mario Benedetti", latinoamericana, uruguay, espanol, "Seix Barral", 1960, "Bolsillo", 10990, 14, 5,
						"Diario de Martín Santomé, un oficinista viudo de Montevideo a punto de jubilarse que vive un inesperado amor con Laura Avellaneda.", false),
				libro("NLA-010", "Como agua para chocolate", "Laura Esquivel", latinoamericana, mexico, espanol, "Debolsillo", 1989, "Bolsillo", 11990, 16, 5,
						"Tita, la hija menor de la familia De la Garza, expresa a través de la cocina el amor por Pedro que le prohíben vivir. Cada capítulo comienza con una receta.", false),
				libro("NLA-011", "El túnel", "Ernesto Sabato", latinoamericana, argentina, espanol, "Seix Barral", 1948, "Bolsillo", 9990, 3, 4,
						"Desde la cárcel, el pintor Juan Pablo Castel cuenta cómo llegó a matar a María Iribarne, la única persona que creyó entender su obra.", false),
				libro("NLA-012", "Aura", "Carlos Fuentes", latinoamericana, mexico, espanol, "Alfaguara", 1962, "Bolsillo", 8990, 13, 4,
						"El joven historiador Felipe Montero acepta un trabajo en la casa de la anciana Consuelo y conoce a su misteriosa sobrina, Aura.", false),
				libro("NLA-013", "Los ríos profundos", "José María Arguedas", latinoamericana, peru, espanol, "Cátedra", 1958, "Tapa blanda", 14990, 8, 3,
						"Ernesto, un adolescente que vive entre el mundo indígena quechua y el de los blancos, narra su paso por un internado en los Andes peruanos.", false),
				libro("NLA-014", "Dom Casmurro", "Machado de Assis", latinoamericana, brasil, portugues, "Companhia das Letras", 1899, "Tapa blanda", 17990, 6, 3,
						"Edición en portugués del clásico brasileño: Bento Santiago recuerda su vida y su matrimonio con Capitu, sembrando la duda sobre una posible infidelidad.", false),
				libro("NLA-015", "El alquimista", "Paulo Coelho", latinoamericana, brasil, espanol, "Planeta", 1988, "Tapa blanda", 13990, 26, 8,
						"Santiago, un joven pastor andaluz, viaja hasta Egipto en busca de un tesoro y aprende a seguir su propia leyenda personal.", false),

				libro("CLA-001", "Don Quijote de la Mancha", "Miguel de Cervantes", clasicos, espana, espanol, "Alfaguara", 1605, "Tapa dura", 29990, 10, 4,
						"Alonso Quijano enloquece leyendo libros de caballerías y sale a recorrer La Mancha como caballero andante junto a su escudero Sancho Panza.", false),
				libro("CLA-002", "Orgullo y prejuicio", "Jane Austen", clasicos, reinoUnido, espanol, "Alba", 1813, "Tapa blanda", 15990, 14, 5,
						"Elizabeth Bennet y el señor Darcy deben superar su orgullo y sus prejuicios en la Inglaterra rural de comienzos del siglo XIX.", false),
				libro("CLA-003", "Pride and Prejudice", "Jane Austen", clasicos, reinoUnido, ingles, "Penguin Classics", 1813, "Bolsillo", 12990, 7, 3,
						"Edición en inglés de la novela de Jane Austen sobre Elizabeth Bennet, sus hermanas y el orgulloso señor Darcy.", false),
				libro("CLA-004", "Crimen y castigo", "Fiódor Dostoievski", clasicos, rusia, espanol, "Alianza", 1866, "Bolsillo", 16990, 2, 3,
						"Raskólnikov, un estudiante pobre de San Petersburgo, comete un asesinato convencido de estar por encima de la moral y luego debe enfrentar la culpa.", false),
				libro("CLA-005", "1984", "George Orwell", clasicos, reinoUnido, espanol, "Debolsillo", 1949, "Bolsillo", 12990, 23, 6,
						"En un Estado totalitario vigilado por el Gran Hermano, Winston Smith trabaja reescribiendo la historia y comienza a rebelarse en secreto.", false),
				libro("CLA-006", "Rebelión en la granja", "George Orwell", clasicos, reinoUnido, espanol, "Debolsillo", 1945, "Bolsillo", 9990, 19, 5,
						"Fábula política en que los animales de una granja expulsan al granjero y terminan gobernados por los cerdos.", false),
				libro("CLA-007", "Frankenstein", "Mary Shelley", clasicos, reinoUnido, espanol, "Alianza", 1818, "Bolsillo", 10990, 15, 5,
						"Víctor Frankenstein da vida a una criatura y luego la abandona, desatando una tragedia. Una obra pionera de la ciencia ficción.", false),
				libro("CLA-008", "Madame Bovary", "Gustave Flaubert", clasicos, francia, espanol, "Cátedra", 1857, "Tapa blanda", 14990, 8, 3,
						"Emma Bovary, casada con un médico de provincia, intenta escapar del tedio inspirada por las novelas románticas que lee.", false),
				libro("CLA-009", "Moby Dick", "Herman Melville", clasicos, estadosUnidos, espanol, "Alianza", 1851, "Tapa blanda", 18990, 6, 3,
						"El marinero Ismael narra la obsesión del capitán Ahab por cazar a la ballena blanca que le arrancó una pierna.", false),
				libro("CLA-010", "El gran Gatsby", "F. Scott Fitzgerald", clasicos, estadosUnidos, espanol, "Debolsillo", 1925, "Bolsillo", 10990, 17, 5,
						"Nick Carraway cuenta la historia del misterioso millonario Jay Gatsby y su amor por Daisy Buchanan en el Nueva York de los años veinte.", false),
				libro("CLA-011", "La metamorfosis", "Franz Kafka", clasicos, republicaCheca, espanol, "Alianza", 1915, "Bolsillo", 7990, 27, 8,
						"Gregorio Samsa despierta una mañana convertido en un enorme insecto, y su familia debe aprender a convivir con él.", false),
				libro("CLA-012", "Cumbres borrascosas", "Emily Brontë", clasicos, reinoUnido, espanol, "Alba", 1847, "Tapa blanda", 15990, 9, 3,
						"La pasión destructiva entre Heathcliff y Catherine Earnshaw marca a dos familias en los páramos de Yorkshire.", false),
				libro("CLA-013", "Los miserables", "Victor Hugo", clasicos, francia, espanol, "Alianza", 1862, "Tapa dura", 27990, 5, 2,
						"Jean Valjean, un expresidiario perseguido por el inspector Javert, intenta rehacer su vida en la Francia del siglo XIX.", false),

				libro("POE-001", "Veinte poemas de amor y una canción desesperada", "Pablo Neruda", poesia, chile, espanol, "Seix Barral", 1924, "Bolsillo", 9990, 40, 10,
						"Segundo libro de Pablo Neruda, publicado cuando tenía 19 años. Incluye el célebre «Poema 20»: «Puedo escribir los versos más tristes esta noche».", true),
				libro("POE-002", "Canto general", "Pablo Neruda", poesia, chile, espanol, "Lumen", 1950, "Tapa dura", 21990, 8, 3,
						"Extenso poemario que canta la historia y la naturaleza de América Latina. Incluye «Alturas de Macchu Picchu».", false),
				libro("POE-003", "Residencia en la tierra", "Pablo Neruda", poesia, chile, espanol, "Cátedra", 1935, "Bolsillo", 12990, 2, 4,
						"Poemas escritos en gran parte durante los años de Neruda como cónsul en Asia, de tono sombrío y con imágenes cercanas al surrealismo.", false),
				libro("POE-004", "Cien sonetos de amor", "Pablo Neruda", poesia, chile, espanol, "Seix Barral", 1959, "Bolsillo", 9990, 18, 5,
						"Sonetos dedicados a Matilde Urrutia, organizados en mañana, mediodía, tarde y noche.", false),
				libro("POE-005", "Desolación", "Gabriela Mistral", poesia, chile, espanol, "Lumen", 1922, "Tapa blanda", 13990, 12, 4,
						"Primer libro de Gabriela Mistral, publicado en Nueva York en 1922. Incluye los «Sonetos de la muerte», con los que ganó los Juegos Florales de 1914.", true),
				libro("POE-006", "Tala", "Gabriela Mistral", poesia, chile, espanol, "Lumen", 1938, "Tapa blanda", 13990, 7, 3,
						"Poemario de Gabriela Mistral cuyas ganancias de la primera edición fueron destinadas a los niños afectados por la Guerra Civil Española.", false),
				libro("POE-007", "Poemas y antipoemas", "Nicanor Parra", poesia, chile, espanol, "Cátedra", 1954, "Bolsillo", 11990, 15, 5,
						"El libro con que Nicanor Parra dio forma a la antipoesía: versos directos, irónicos y cercanos al habla cotidiana.", false),
				libro("POE-008", "Altazor", "Vicente Huidobro", poesia, chile, espanol, "Cátedra", 1931, "Bolsillo", 10990, 10, 4,
						"Poema extenso en siete cantos que narra la caída de Altazor en paracaídas. Es la máxima expresión del creacionismo de Huidobro.", false),
				libro("POE-009", "Purgatorio", "Raúl Zurita", poesia, chile, espanol, "Editorial Universitaria", 1979, "Tapa blanda", 12990, 6, 3,
						"Primer libro de Raúl Zurita, que mezcla poemas, imágenes y documentos médicos para hablar del dolor y la identidad.", false),
				libro("POE-010", "Los heraldos negros", "César Vallejo", poesia, peru, espanol, "Cátedra", 1918, "Bolsillo", 9990, 9, 3,
						"Primer poemario de César Vallejo, que se abre con el verso «Hay golpes en la vida, tan fuertes... ¡Yo no sé!».", false),
				libro("POE-011", "Romancero gitano", "Federico García Lorca", poesia, espana, espanol, "Cátedra", 1928, "Bolsillo", 9990, 13, 4,
						"Dieciocho romances que recrean el mundo gitano de Andalucía, entre ellos el «Romance sonámbulo».", false),
				libro("POE-012", "Hojas de hierba", "Walt Whitman", poesia, estadosUnidos, espanol, "Lumen", 1855, "Tapa dura", 19990, 5, 2,
						"La obra de toda la vida de Walt Whitman, que amplió en sucesivas ediciones. Incluye «Canto de mí mismo».", false),
				libro("POE-013", "Sonetos de la muerte (cuadernillo de regalo)", "Gabriela Mistral", poesia, chile, espanol, "Duoc Holmes", 1914, "Cuadernillo", 0, 100, 0,
						"Cuadernillo de regalo con los «Sonetos de la muerte», los poemas con que Gabriela Mistral ganó los Juegos Florales de Santiago en 1914. Precio GRATIS.", false),

				libro("MIS-001", "Estudio en escarlata", "Arthur Conan Doyle", misterio, reinoUnido, espanol, "Alianza", 1887, "Bolsillo", 10990, 3, 5,
						"La primera aventura de Sherlock Holmes: el día en que conoce al doctor Watson y ambos investigan un crimen en una casa deshabitada de Londres.", true),
				libro("MIS-002", "El signo de los cuatro", "Arthur Conan Doyle", misterio, reinoUnido, espanol, "Alianza", 1890, "Bolsillo", 10990, 14, 5,
						"Mary Morstan acude a Holmes y Watson por un misterio que involucra un tesoro de la India y un pacto entre cuatro hombres.", false),
				libro("MIS-003", "Las aventuras de Sherlock Holmes", "Arthur Conan Doyle", misterio, reinoUnido, espanol, "Alianza", 1892, "Tapa blanda", 14990, 20, 6,
						"Doce relatos de Sherlock Holmes, entre ellos «Escándalo en Bohemia», donde aparece Irene Adler, y «La liga de los pelirrojos».", false),
				libro("MIS-004", "El sabueso de los Baskerville", "Arthur Conan Doyle", misterio, reinoUnido, espanol, "Alianza", 1902, "Bolsillo", 11990, 25, 8,
						"Holmes y Watson investigan la leyenda de un perro infernal que persigue a la familia Baskerville en los páramos de Dartmoor.", true),
				libro("MIS-005", "The Hound of the Baskervilles", "Arthur Conan Doyle", misterio, reinoUnido, ingles, "Penguin Classics", 1902, "Bolsillo", 12990, 8, 3,
						"Edición en inglés de la novela más famosa de Sherlock Holmes, ambientada en los páramos de Dartmoor.", false),
				libro("MIS-006", "Asesinato en el Orient Express", "Agatha Christie", misterio, reinoUnido, espanol, "Planeta", 1934, "Bolsillo", 11990, 18, 5,
						"Hércules Poirot investiga el asesinato de un pasajero del Orient Express, detenido por la nieve, donde todos parecen tener una coartada.", false),
				libro("MIS-007", "Murder on the Orient Express", "Agatha Christie", misterio, reinoUnido, ingles, "HarperCollins", 1934, "Bolsillo", 13990, 6, 3,
						"Edición en inglés del célebre caso de Hércules Poirot a bordo del Orient Express.", false),
				libro("MIS-008", "Y no quedó ninguno", "Agatha Christie", misterio, reinoUnido, espanol, "Espasa", 1939, "Bolsillo", 11990, 15, 5,
						"Diez desconocidos son invitados a una isla y van muriendo uno a uno, siguiendo una canción infantil. Es la novela más vendida de Agatha Christie.", false),
				libro("MIS-009", "El asesinato de Roger Ackroyd", "Agatha Christie", misterio, reinoUnido, espanol, "Planeta", 1926, "Bolsillo", 11990, 10, 4,
						"Hércules Poirot, retirado en un pueblo inglés, investiga la muerte de Roger Ackroyd en una novela famosa por su sorprendente final.", false),
				libro("MIS-010", "Los crímenes de la calle Morgue", "Edgar Allan Poe", misterio, estadosUnidos, espanol, "Alianza", 1841, "Bolsillo", 8990, 12, 4,
						"Considerado el primer relato policial moderno, presenta al detective C. Auguste Dupin resolviendo un doble crimen en París.", false),
				libro("MIS-011", "El halcón maltés", "Dashiell Hammett", misterio, estadosUnidos, espanol, "Alianza", 1930, "Bolsillo", 11990, 7, 3,
						"El detective privado Sam Spade se ve envuelto en la búsqueda de una valiosa estatuilla en San Francisco. Un clásico de la novela negra.", false),
				libro("MIS-012", "El sueño eterno", "Raymond Chandler", misterio, estadosUnidos, espanol, "Debolsillo", 1939, "Bolsillo", 11990, 9, 3,
						"Primera novela de Philip Marlowe: el detective es contratado por el general Sternwood por un caso de chantaje que se complica en Los Ángeles.", false),
				libro("MIS-013", "El nombre de la rosa", "Umberto Eco", misterio, italia, espanol, "Lumen", 1980, "Tapa blanda", 21990, 11, 4,
						"En una abadía del siglo XIV, fray Guillermo de Baskerville y el novicio Adso de Melk investigan una serie de muertes misteriosas.", false),
				libro("MIS-014", "La sombra del viento", "Carlos Ruiz Zafón", misterio, espana, espanol, "Planeta", 2001, "Tapa blanda", 19990, 16, 5,
						"En la Barcelona de posguerra, Daniel Sempere encuentra en el Cementerio de los Libros Olvidados una novela de Julián Carax e intenta descubrir su misterio.", false),
				libro("MIS-015", "Los hombres que no amaban a las mujeres", "Stieg Larsson", misterio, suecia, espanol, "Destino", 2005, "Tapa blanda", 18990, 10, 4,
						"Primera novela de la serie Millennium: el periodista Mikael Blomkvist y la hacker Lisbeth Salander investigan una desaparición ocurrida décadas atrás.", false),
				libro("MIS-016", "La ciudad está triste", "Ramón Díaz Eterovic", misterio, chile, espanol, "LOM Ediciones", 1987, "Tapa blanda", 12990, 8, 3,
						"Primera novela del detective Heredia, un investigador privado solitario que recorre las calles de Santiago acompañado de su gato Simenon.", false),
				libro("MIS-017", "¿Quién mató a Cristián Kustermann?", "Roberto Ampuero", misterio, chile, espanol, "Debolsillo", 1993, "Bolsillo", 11990, 9, 3,
						"Primera novela protagonizada por Cayetano Brulé, un detective de origen cubano radicado en Valparaíso.", false),

				libro("INF-001", "Papelucho", "Marcela Paz", infantil, chile, espanol, "Editorial Universitaria", 1947, "Tapa blanda", 9990, 30, 8,
						"El diario de vida de Papelucho, un niño de ocho años que cuenta con humor e imaginación sus travesuras y su manera de ver el mundo.", true),
				libro("INF-002", "El principito", "Antoine de Saint-Exupéry", infantil, francia, espanol, "Salamandra", 1943, "Tapa dura", 12990, 5, 5,
						"Un aviador perdido en el desierto del Sahara conoce a un pequeño príncipe venido de otro planeta. Una fábula sobre la amistad y lo esencial.", true),
				libro("INF-003", "Le Petit Prince", "Antoine de Saint-Exupéry", infantil, francia, frances, "Gallimard", 1943, "Bolsillo", 11990, 6, 2,
						"Edición en francés de la obra de Antoine de Saint-Exupéry, con las ilustraciones originales del autor.", false),
				libro("INF-004", "Harry Potter y la piedra filosofal", "J. K. Rowling", infantil, reinoUnido, espanol, "Salamandra", 1997, "Tapa blanda", 17990, 22, 6,
						"Harry descubre en su undécimo cumpleaños que es un mago y comienza su primer año en el Colegio Hogwarts de Magia y Hechicería.", false),
				libro("INF-005", "Harry Potter and the Philosopher's Stone", "J. K. Rowling", infantil, reinoUnido, ingles, "Bloomsbury", 1997, "Tapa blanda", 18990, 7, 3,
						"Edición en inglés del primer libro de la saga de Harry Potter.", false),
				libro("INF-006", "La historia interminable", "Michael Ende", infantil, alemania, espanol, "Alfaguara", 1979, "Tapa dura", 22990, 8, 3,
						"Bastián, un niño que se refugia en los libros, lee la historia del reino de Fantasía y termina formando parte de ella.", false),
				libro("INF-007", "Momo", "Michael Ende", infantil, alemania, espanol, "Alfaguara", 1973, "Tapa blanda", 14990, 12, 4,
						"Momo, una niña con el don de saber escuchar, se enfrenta a los hombres grises, que roban el tiempo a las personas.", false),
				libro("INF-008", "El hobbit", "J. R. R. Tolkien", infantil, reinoUnido, espanol, "Minotauro", 1937, "Tapa blanda", 16990, 15, 5,
						"Bilbo Bolsón deja la tranquilidad de su hogar para acompañar al mago Gandalf y a trece enanos en busca del tesoro custodiado por el dragón Smaug.", false),
				libro("INF-009", "Alicia en el país de las maravillas", "Lewis Carroll", infantil, reinoUnido, espanol, "Alianza", 1865, "Edición ilustrada", 15990, 9, 3,
						"Alicia sigue a un conejo blanco hasta su madriguera y cae en un mundo absurdo habitado por el Sombrerero y la Reina de Corazones.", false),
				libro("INF-010", "Charlie y la fábrica de chocolate", "Roald Dahl", infantil, reinoUnido, espanol, "Alfaguara", 1964, "Tapa blanda", 10990, 18, 5,
						"Charlie Bucket encuentra uno de los cinco boletos dorados que permiten visitar la misteriosa fábrica de chocolate de Willy Wonka.", false),
				libro("INF-011", "Matilda", "Roald Dahl", infantil, reinoUnido, espanol, "Alfaguara", 1988, "Tapa blanda", 10990, 14, 5,
						"Matilda, una niña brillante y gran lectora, enfrenta a sus despreocupados padres y a la temible directora de su escuela.", false),
				libro("INF-012", "Cuentos de la selva", "Horacio Quiroga", infantil, uruguay, espanol, "Alfaguara", 1918, "Edición ilustrada", 11990, 10, 4,
						"Cuentos protagonizados por animales de la selva, como «La tortuga gigante» y «Las medias de los flamencos».", false),
				libro("INF-013", "Ami, el niño de las estrellas", "Enrique Barrios", infantil, chile, espanol, "Planeta", 1986, "Tapa blanda", 11990, 13, 4,
						"Pedrito, un niño chileno, conoce a Ami, un pequeño extraterrestre que lo lleva a recorrer el universo y le habla del amor.", false)));
	}

	private static void cargarBlogs(List<Libro> libros, BlogRepository blogs) {
		blogs.save(blog("Caso curioso #1: la profesora que ganó el Nobel",
				"Antes de ser Gabriela Mistral fue Lucila Godoy, una profesora del valle de Elqui. Revisamos cómo una maestra llegó a ser la primera autora latinoamericana en recibir el Premio Nobel de Literatura.",
				LocalDate.of(2026, 8, 12), 4, libro(libros, "POE-005"), List.of(
						parrafo("Lucila Godoy Alcayaga nació el 7 de abril de 1889 en Vicuña, en el valle de Elqui. Antes de que el mundo la conociera como Gabriela Mistral, se ganó la vida como profesora en escuelas de distintos rincones de Chile."),
						subtitulo("Un seudónimo y un concurso"),
						parrafo("En 1914 se presentó a los Juegos Florales de Santiago con los «Sonetos de la muerte» y obtuvo el primer premio. Esos poemas la dieron a conocer y más tarde formaron parte de Desolación, su primer libro, publicado en Nueva York en 1922."),
						subtitulo("De la sala de clases al mundo"),
						parrafo("Ese mismo año viajó a México invitada a colaborar en la reforma educacional de ese país. Desde entonces vivió gran parte de su vida fuera de Chile, sin dejar nunca de escribir sobre la infancia, la maternidad y la tierra."),
						parrafo("En 1945 recibió el Premio Nobel de Literatura y se convirtió en la primera autora latinoamericana en obtenerlo. Murió en Nueva York el 10 de enero de 1957."),
						subtitulo("Tres datos para la próxima conversación"),
						item("Lucila Godoy firmó sus poemas como Gabriela Mistral, el nombre con que hoy la conoce el mundo."),
						item("Su rostro aparece en el billete chileno de 5.000 pesos."),
						item("Los «Sonetos de la muerte» que la hicieron famosa están en nuestro cuadernillo de regalo."),
						parrafo("Si quieres leerla desde el principio, Desolación sigue siendo la mejor puerta de entrada a su obra."))));

		blogs.save(blog("Caso curioso #2: el día que Conan Doyle mató a Sherlock Holmes",
				"En 1893 Arthur Conan Doyle decidió terminar con su detective más famoso. Los lectores no se lo perdonaron y, diez años después, Holmes estaba de vuelta en Baker Street.",
				LocalDate.of(2026, 8, 28), 5, libro(libros, "MIS-004"), List.of(
						parrafo("Sherlock Holmes apareció por primera vez en 1887, en la novela Estudio en escarlata. Su creador, Arthur Conan Doyle, era médico y se inspiró en parte en Joseph Bell, uno de sus profesores en Edimburgo, famoso por deducir la vida de sus pacientes con solo observarlos."),
						subtitulo("Un final en las cataratas"),
						parrafo("Con los años, Doyle sintió que el detective le quitaba tiempo para otros proyectos. En el relato «El problema final», publicado en 1893, Holmes cae a las cataratas de Reichenbach mientras lucha con su archienemigo, el profesor Moriarty."),
						parrafo("La reacción de los lectores fue inmediata: miles de personas cancelaron su suscripción a The Strand Magazine, la revista que publicaba sus historias."),
						subtitulo("El regreso"),
						parrafo("Entre 1901 y 1902 se publicó por entregas El sabueso de los Baskerville, una aventura situada antes de la muerte del detective. En 1903, con «La aventura de la casa vacía», Doyle lo trajo de vuelta."),
						subtitulo("Para leer como un detective"),
						item("Partir por Estudio en escarlata, donde Holmes y Watson se conocen."),
						item("Seguir con El signo de los cuatro y Las aventuras de Sherlock Holmes."),
						item("Dejar El sabueso de los Baskerville para una noche de niebla."),
						parrafo("Holmes vivía en el 221B de Baker Street, en Londres. Que nuestra dirección sea Calle Baker 221B no es casualidad, aunque aquí no resolvemos crímenes: solo recomendamos buenos libros."))));

		blogs.save(blog("Caso curioso #3: un best seller escrito a los 19 años",
				"Veinte poemas de amor y una canción desesperada se publicó en 1924, cuando su autor tenía 19 años. Un siglo después sigue siendo uno de los libros de poesía más vendidos en español.",
				LocalDate.of(2026, 9, 10), 4, libro(libros, "POE-001"), List.of(
						parrafo("Ricardo Eliécer Neftalí Reyes Basoalto nació el 12 de julio de 1904 en Parral. Muy joven comenzó a firmar como Pablo Neruda, un seudónimo que suele relacionarse con el escritor checo Jan Neruda."),
						subtitulo("Un libro de juventud"),
						parrafo("En 1924, con 19 años, publicó Veinte poemas de amor y una canción desesperada. El libro se convirtió en uno de los poemarios más vendidos de la lengua española."),
						subtitulo("Después de los veinte poemas"),
						parrafo("Neruda siguió escribiendo durante casi cincuenta años: Residencia en la tierra, Canto general y Cien sonetos de amor son algunas de sus obras. En 1971 recibió el Premio Nobel de Literatura."),
						subtitulo("Cómo leerlo por primera vez"),
						item("Leerlo en voz alta: muchos de sus versos piden ser dichos."),
						item("Partir por el «Poema 20» y luego volver al comienzo."),
						item("Terminar con la «Canción desesperada», que cierra el libro."),
						parrafo("Es un libro breve, ideal para llevar a todas partes: por eso lo tenemos en edición de bolsillo."))));
	}

	private static Categoria categoria(List<Categoria> categorias, String codigo) {
		return categorias.stream().filter(c -> c.getCodigo().equals(codigo)).findFirst().orElseThrow();
	}

	private static Pais pais(List<Pais> paises, String nombre) {
		return paises.stream().filter(p -> p.getNombre().equals(nombre)).findFirst().orElseThrow();
	}

	private static Idioma idioma(List<Idioma> idiomas, String nombre) {
		return idiomas.stream().filter(i -> i.getNombre().equals(nombre)).findFirst().orElseThrow();
	}

	private static Libro libro(List<Libro> libros, String codigo) {
		return libros.stream().filter(l -> l.getCodigo().equals(codigo)).findFirst().orElse(null);
	}

	private static Comuna comuna(ComunaRepository comunas, String nombre, String region) {
		return comunas.findByNombreAndRegionNombre(nombre, region)
				.orElseThrow(() -> new IllegalStateException("No existe la comuna " + nombre + " en " + region));
	}

	private static Libro libro(String codigo, String titulo, String autor, Categoria categoria, Pais pais, Idioma idioma,
			String editorial, int anio, String formato, int precio, int stock, int stockCritico, String descripcion,
			boolean destacado) {
		Libro l = new Libro();
		l.setCodigo(codigo);
		l.setTitulo(titulo);
		l.setAutor(autor);
		l.setCategoria(categoria);
		l.setPais(pais);
		l.setIdioma(idioma);
		l.setEditorial(editorial);
		l.setAnioPublicacion(anio);
		l.setFormato(formato);
		l.setPrecio(BigDecimal.valueOf(precio));
		l.setStock(stock);
		l.setStockCritico(stockCritico);
		l.setAlt("Portada de " + titulo);
		l.setDescripcion(descripcion);
		l.setDestacado(destacado);
		l.setPublicado(true);
		return l;
	}

	private static Blog blog(String titulo, String resumen, LocalDate fecha, int minutos, Libro libro, List<BloqueBlog> bloques) {
		Blog b = new Blog();
		b.setTitulo(titulo);
		b.setResumen(resumen);
		b.setTema("Datos curiosos");
		b.setMinutosLectura(minutos);
		b.setFechaPublicacion(fecha);
		b.setLibro(libro);
		b.setBloques(new ArrayList<>(bloques));
		return b;
	}

	private static BloqueBlog parrafo(String texto) {
		return new BloqueBlog("parrafo", texto);
	}

	private static BloqueBlog subtitulo(String texto) {
		return new BloqueBlog("subtitulo", texto);
	}

	private static BloqueBlog item(String texto) {
		return new BloqueBlog("item", texto);
	}

	private static Usuario usuario(String run, String nombre, String apellidos, String correo, String tipo,
			Comuna comuna, String direccion, LocalDate fechaNacimiento, LocalDateTime fechaRegistro,
			LocalDateTime ultimoAcceso, String contrasenaHash) {
		Usuario u = new Usuario();
		u.setRun(run);
		u.setNombre(nombre);
		u.setApellidos(apellidos);
		u.setCorreo(correo);
		u.setTipo(tipo);
		u.setComuna(comuna);
		u.setDireccion(direccion);
		u.setFechaNacimiento(fechaNacimiento);
		u.setFechaRegistro(fechaRegistro);
		u.setUltimoAcceso(ultimoAcceso);
		u.setContrasenaHash(contrasenaHash);
		return u;
	}
}
