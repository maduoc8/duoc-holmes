package com.duocholmes.service;

import com.duocholmes.entity.Pais;
import com.duocholmes.exception.RecursoNoEncontradoException;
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

	@Transactional(readOnly = true)
	public List<Pais> listar() {
		return paisRepository.findAll(Sort.by("nombre"));
	}

	@Transactional(readOnly = true)
	public Pais buscarPorId(Long id) {
		return paisRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("País", id));
	}
}
