package com.duocholmes.service;

import com.duocholmes.entity.Comuna;
import com.duocholmes.entity.Region;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.repository.ComunaRepository;
import com.duocholmes.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RegionService {

	private final RegionRepository regionRepository;
	private final ComunaRepository comunaRepository;

	@Transactional(readOnly = true)
	public List<Region> listar() {
		return regionRepository.findAll(Sort.by("id"));
	}

	@Transactional(readOnly = true)
	public List<Comuna> listarComunas(Long regionId) {
		if (!regionRepository.existsById(regionId)) {
			throw new RecursoNoEncontradoException("Región", regionId);
		}
		return comunaRepository.findByRegionIdOrderByNombreAsc(regionId);
	}
}
