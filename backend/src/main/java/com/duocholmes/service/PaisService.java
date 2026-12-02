package com.duocholmes.service;

import com.duocholmes.entity.Pais;
import com.duocholmes.exception.ConflictoException;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.repository.LibroRepository;
import com.duocholmes.repository.PaisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaisService {

	private final PaisRepository paisRepository;
	private final LibroRepository libroRepository;

	@Transactional(readOnly = true)
	public List<Pais> listar() {
		return paisRepository.findAll(Sort.by("nombre"));
	}

	@Transactional(readOnly = true)
	public Pais buscarPorId(Long id) {
		return paisRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("País", id));
	}

	@Transactional
	public Pais crear(Pais pais) {
		pais.setId(null);
		pais.setNombre(pais.getNombre().trim());
		if (paisRepository.existsByNombreIgnoreCase(pais.getNombre())) {
			throw new ConflictoException("Ya existe un país con el nombre " + pais.getNombre());
		}
		return paisRepository.save(pais);
	}

	@Transactional
	public Pais actualizar(Long id, Pais datos) {
		Pais existente = buscarPorId(id);
		String nombre = datos.getNombre().trim();
		if (paisRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
			throw new ConflictoException("Ya existe otro país con el nombre " + nombre);
		}
		existente.setNombre(nombre);
		return paisRepository.save(existente);
	}

	@Transactional
	public void eliminar(Long id) {
		Pais pais = buscarPorId(id);
		if (libroRepository.existsByPaisId(id)) {
			throw new ConflictoException("El país " + pais.getNombre() + " tiene libros asociados y no se puede eliminar");
		}
		paisRepository.delete(pais);
	}
}
