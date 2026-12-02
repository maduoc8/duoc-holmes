package com.duocholmes.service;

import com.duocholmes.entity.Idioma;
import com.duocholmes.exception.ConflictoException;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.repository.IdiomaRepository;
import com.duocholmes.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IdiomaService {

	private final IdiomaRepository idiomaRepository;
	private final LibroRepository libroRepository;

	@Transactional(readOnly = true)
	public List<Idioma> listar() {
		return idiomaRepository.findAll(Sort.by("nombre"));
	}

	@Transactional(readOnly = true)
	public Idioma buscarPorId(Long id) {
		return idiomaRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Idioma", id));
	}

	@Transactional
	public Idioma crear(Idioma idioma) {
		idioma.setId(null);
		idioma.setNombre(idioma.getNombre().trim());
		if (idiomaRepository.existsByNombreIgnoreCase(idioma.getNombre())) {
			throw new ConflictoException("Ya existe un idioma con el nombre " + idioma.getNombre());
		}
		return idiomaRepository.save(idioma);
	}

	@Transactional
	public Idioma actualizar(Long id, Idioma datos) {
		Idioma existente = buscarPorId(id);
		String nombre = datos.getNombre().trim();
		if (idiomaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
			throw new ConflictoException("Ya existe otro idioma con el nombre " + nombre);
		}
		existente.setNombre(nombre);
		return idiomaRepository.save(existente);
	}

	@Transactional
	public void eliminar(Long id) {
		Idioma idioma = buscarPorId(id);
		if (libroRepository.existsByIdiomaId(id)) {
			throw new ConflictoException("El idioma " + idioma.getNombre() + " tiene libros asociados y no se puede eliminar");
		}
		idiomaRepository.delete(idioma);
	}
}
