package com.duocholmes.service;

import com.duocholmes.entity.Categoria;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

	private final CategoriaRepository categoriaRepository;

	@Transactional(readOnly = true)
	public List<Categoria> listar() {
		return categoriaRepository.findAll(Sort.by("id"));
	}

	@Transactional(readOnly = true)
	public Categoria buscarPorId(Long id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
	}
}
