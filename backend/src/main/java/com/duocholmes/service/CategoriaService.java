package com.duocholmes.service;

import com.duocholmes.entity.Categoria;
import com.duocholmes.exception.ConflictoException;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.repository.CategoriaRepository;
import com.duocholmes.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

	private final CategoriaRepository categoriaRepository;
	private final LibroRepository libroRepository;

	@Transactional(readOnly = true)
	public List<Categoria> listar() {
		return categoriaRepository.findAll(Sort.by("id"));
	}

	@Transactional(readOnly = true)
	public Categoria buscarPorId(Long id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
	}

	@Transactional
	public Categoria crear(Categoria categoria) {
		categoria.setId(null);
		categoria.setCodigo(categoria.getCodigo().trim().toLowerCase());
		categoria.setNombre(categoria.getNombre().trim());
		if (categoriaRepository.existsByCodigoIgnoreCase(categoria.getCodigo())) {
			throw new ConflictoException("Ya existe una categoría con el código " + categoria.getCodigo());
		}
		if (categoriaRepository.existsByNombreIgnoreCase(categoria.getNombre())) {
			throw new ConflictoException("Ya existe una categoría con el nombre " + categoria.getNombre());
		}
		return categoriaRepository.save(categoria);
	}

	@Transactional
	public Categoria actualizar(Long id, Categoria datos) {
		Categoria existente = buscarPorId(id);
		String codigo = datos.getCodigo().trim().toLowerCase();
		String nombre = datos.getNombre().trim();
		if (categoriaRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
			throw new ConflictoException("Ya existe otra categoría con el código " + codigo);
		}
		if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
			throw new ConflictoException("Ya existe otra categoría con el nombre " + nombre);
		}
		existente.setCodigo(codigo);
		existente.setNombre(nombre);
		return categoriaRepository.save(existente);
	}

	@Transactional
	public void eliminar(Long id) {
		Categoria categoria = buscarPorId(id);
		if (libroRepository.existsByCategoriaId(id)) {
			throw new ConflictoException("La categoría " + categoria.getNombre() + " tiene libros asociados y no se puede eliminar");
		}
		categoriaRepository.delete(categoria);
	}
}
