package com.duocholmes.service;

import com.duocholmes.entity.Categoria;
import com.duocholmes.entity.Idioma;
import com.duocholmes.entity.ImagenLibro;
import com.duocholmes.entity.Libro;
import com.duocholmes.entity.Pais;
import com.duocholmes.exception.ConflictoException;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.exception.SolicitudInvalidaException;
import com.duocholmes.repository.BlogRepository;
import com.duocholmes.repository.CategoriaRepository;
import com.duocholmes.repository.DetallePedidoRepository;
import com.duocholmes.repository.IdiomaRepository;
import com.duocholmes.repository.ImagenLibroRepository;
import com.duocholmes.repository.LibroRepository;
import com.duocholmes.repository.PaisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LibroService {

	private static final Set<String> TIPOS_DE_IMAGEN = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

	private final LibroRepository libroRepository;
	private final CategoriaRepository categoriaRepository;
	private final PaisRepository paisRepository;
	private final IdiomaRepository idiomaRepository;
	private final DetallePedidoRepository detallePedidoRepository;
	private final ImagenLibroRepository imagenLibroRepository;
	private final BlogRepository blogRepository;

	@Transactional(readOnly = true)
	public List<Libro> listar(boolean soloPublicados) {
		return buscar(soloPublicados, null, null, null, null, null);
	}

	@Transactional(readOnly = true)
	public List<Libro> buscar(boolean soloPublicados, String categoria, Long paisId, Long idiomaId, String autor, String texto) {
		String codigoCategoria = sinBlancos(categoria);
		String autorBuscado = sinBlancos(autor);
		String textoBuscado = sinBlancos(texto);
		return libroRepository.buscar(
				soloPublicados,
				codigoCategoria,
				paisId,
				idiomaId,
				autorBuscado == null ? null : autorBuscado.toLowerCase(Locale.ROOT),
				textoBuscado == null ? null : "%" + textoBuscado.toLowerCase(Locale.ROOT) + "%");
	}

	@Transactional(readOnly = true)
	public List<String> listarAutores(boolean soloPublicados) {
		return libroRepository.listarAutores(soloPublicados);
	}

	@Transactional(readOnly = true)
	public Libro buscarPorId(Long id) {
		return libroRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Libro", id));
	}

	@Transactional
	public Libro crear(Libro libro) {
		libro.setId(null);
		libro.setCodigo(libro.getCodigo().trim().toUpperCase());
		if (libroRepository.existsByCodigoIgnoreCase(libro.getCodigo())) {
			throw new ConflictoException("Ya existe un libro con el código " + libro.getCodigo());
		}
		validarAnio(libro.getAnioPublicacion());
		libro.setCategoria(categoriaExistente(libro.getCategoria()));
		libro.setPais(paisExistente(libro.getPais()));
		libro.setIdioma(idiomaExistente(libro.getIdioma()));
		completarAlt(libro);
		return libroRepository.save(libro);
	}

	@Transactional
	public Libro actualizar(Long id, Libro datos) {
		Libro existente = buscarPorId(id);
		String codigo = datos.getCodigo().trim().toUpperCase();
		if (libroRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
			throw new ConflictoException("Ya existe otro libro con el código " + codigo);
		}
		validarAnio(datos.getAnioPublicacion());
		existente.setCodigo(codigo);
		existente.setTitulo(datos.getTitulo());
		existente.setAutor(datos.getAutor());
		existente.setCategoria(categoriaExistente(datos.getCategoria()));
		existente.setPais(paisExistente(datos.getPais()));
		existente.setIdioma(idiomaExistente(datos.getIdioma()));
		existente.setEditorial(datos.getEditorial());
		existente.setAnioPublicacion(datos.getAnioPublicacion());
		existente.setFormato(datos.getFormato());
		existente.setPrecio(datos.getPrecio());
		existente.setStock(datos.getStock());
		existente.setStockCritico(datos.getStockCritico());
		existente.setAlt(datos.getAlt());
		existente.setDescripcion(datos.getDescripcion());
		existente.setDestacado(datos.isDestacado());
		existente.setPublicado(datos.isPublicado());
		completarAlt(existente);
		return libroRepository.save(existente);
	}

	@Transactional
	public void eliminar(Long id) {
		Libro libro = buscarPorId(id);
		if (detallePedidoRepository.existsByLibroId(id)) {
			throw new ConflictoException("El libro " + libro.getCodigo()
					+ " aparece en pedidos y no se puede eliminar. Desmárcalo como publicado para ocultarlo de la tienda.");
		}
		blogRepository.findByLibroId(id).forEach(blog -> blog.setLibro(null));
		imagenLibroRepository.findById(id).ifPresent(imagenLibroRepository::delete);
		libroRepository.delete(libro);
	}

	@Transactional(readOnly = true)
	public ImagenLibro obtenerImagen(Long id) {
		return imagenLibroRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Imagen del libro", id));
	}

	@Transactional
	public Libro guardarImagen(Long id, byte[] datos, String tipo) {
		Libro libro = buscarPorId(id);
		if (datos == null || datos.length == 0) {
			throw new SolicitudInvalidaException("Debe adjuntar una imagen en el campo \"archivo\"");
		}
		if (tipo == null || !TIPOS_DE_IMAGEN.contains(tipo)) {
			throw new SolicitudInvalidaException("La imagen debe ser JPG, PNG, WEBP o GIF");
		}

		ImagenLibro imagen = imagenLibroRepository.findById(id).orElseGet(ImagenLibro::new);
		imagen.setLibro(libro);
		imagen.setDatos(datos);
		imagen.setTipo(tipo);
		imagenLibroRepository.save(imagen);

		libro.setImagen("/api/libros/" + id + "/imagen?v=" + System.currentTimeMillis());
		return libroRepository.save(libro);
	}

	@Transactional
	public void eliminarImagen(Long id) {
		Libro libro = buscarPorId(id);
		imagenLibroRepository.findById(id).ifPresent(imagenLibroRepository::delete);
		libro.setImagen(null);
		libroRepository.save(libro);
	}

	private Categoria categoriaExistente(Categoria referencia) {
		if (referencia == null || referencia.getId() == null) {
			throw new SolicitudInvalidaException("Debe indicar la categoría del libro: \"categoria\": {\"id\": ...}");
		}
		return categoriaRepository.findById(referencia.getId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Categoría", referencia.getId()));
	}

	private Pais paisExistente(Pais referencia) {
		if (referencia == null || referencia.getId() == null) {
			throw new SolicitudInvalidaException("Debe indicar el país del libro: \"pais\": {\"id\": ...}");
		}
		return paisRepository.findById(referencia.getId())
				.orElseThrow(() -> new RecursoNoEncontradoException("País", referencia.getId()));
	}

	private Idioma idiomaExistente(Idioma referencia) {
		if (referencia == null || referencia.getId() == null) {
			throw new SolicitudInvalidaException("Debe indicar el idioma del libro: \"idioma\": {\"id\": ...}");
		}
		return idiomaRepository.findById(referencia.getId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Idioma", referencia.getId()));
	}

	private static void validarAnio(Integer anio) {
		if (anio != null && anio > Year.now().getValue()) {
			throw new SolicitudInvalidaException("El año de publicación no puede ser posterior al año actual");
		}
	}

	private static void completarAlt(Libro libro) {
		if (libro.getAlt() == null || libro.getAlt().isBlank()) {
			libro.setAlt(libro.getTitulo());
		}
	}

	private static String sinBlancos(String valor) {
		return valor == null || valor.isBlank() ? null : valor.trim();
	}
}
