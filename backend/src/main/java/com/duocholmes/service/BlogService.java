package com.duocholmes.service;

import com.duocholmes.entity.Blog;
import com.duocholmes.entity.Libro;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.exception.SolicitudInvalidaException;
import com.duocholmes.repository.BlogRepository;
import com.duocholmes.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogService {

	private final BlogRepository blogRepository;
	private final LibroRepository libroRepository;

	@Transactional(readOnly = true)
	public List<Blog> listar() {
		return blogRepository.findAll(Sort.by("fechaPublicacion").and(Sort.by("id")));
	}

	@Transactional(readOnly = true)
	public Blog buscarPorId(Long id) {
		return blogRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Blog", id));
	}

	@Transactional
	public Blog crear(Blog blog) {
		blog.setId(null);
		blog.setLibro(libroOpcional(blog.getLibro()));
		if (blog.getFechaPublicacion() == null) {
			blog.setFechaPublicacion(LocalDate.now());
		}
		blog.setBloques(blog.getBloques() == null ? new ArrayList<>() : new ArrayList<>(blog.getBloques()));
		return blogRepository.save(blog);
	}

	@Transactional
	public Blog actualizar(Long id, Blog datos) {
		Blog existente = buscarPorId(id);
		existente.setTitulo(datos.getTitulo());
		existente.setResumen(datos.getResumen());
		existente.setTema(datos.getTema());
		existente.setMinutosLectura(datos.getMinutosLectura());
		if (datos.getFechaPublicacion() != null) {
			existente.setFechaPublicacion(datos.getFechaPublicacion());
		}
		existente.setLibro(libroOpcional(datos.getLibro()));
		existente.getBloques().clear();
		if (datos.getBloques() != null) {
			existente.getBloques().addAll(datos.getBloques());
		}
		return blogRepository.save(existente);
	}

	@Transactional
	public void eliminar(Long id) {
		blogRepository.delete(buscarPorId(id));
	}

	private Libro libroOpcional(Libro referencia) {
		if (referencia == null) {
			return null;
		}
		if (referencia.getId() == null) {
			throw new SolicitudInvalidaException("Para enlazar un libro indique su id: \"libro\": {\"id\": ...}, o envíe \"libro\": null");
		}
		return libroRepository.findById(referencia.getId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Libro", referencia.getId()));
	}
}
