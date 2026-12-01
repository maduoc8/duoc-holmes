package com.duocholmes.service;

import com.duocholmes.entity.Idioma;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.repository.IdiomaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IdiomaService {

	private final IdiomaRepository idiomaRepository;

	@Transactional(readOnly = true)
	public List<Idioma> listar() {
		return idiomaRepository.findAll(Sort.by("nombre"));
	}

	@Transactional(readOnly = true)
	public Idioma buscarPorId(Long id) {
		return idiomaRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Idioma", id));
	}
}
