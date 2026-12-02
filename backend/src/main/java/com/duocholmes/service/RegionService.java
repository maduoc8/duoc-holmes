package com.duocholmes.service;

import com.duocholmes.entity.Comuna;
import com.duocholmes.entity.Region;
import com.duocholmes.exception.ConflictoException;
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
	public Region buscarPorId(Long id) {
		return regionRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Región", id));
	}

	@Transactional(readOnly = true)
	public List<Comuna> listarComunas(Long regionId) {
		if (!regionRepository.existsById(regionId)) {
			throw new RecursoNoEncontradoException("Región", regionId);
		}
		return comunaRepository.findByRegionIdOrderByNombreAsc(regionId);
	}

	@Transactional
	public Region crear(Region region) {
		region.setId(null);
		region.setNombre(region.getNombre().trim());
		if (regionRepository.existsByNombreIgnoreCase(region.getNombre())) {
			throw new ConflictoException("Ya existe una región con el nombre " + region.getNombre());
		}
		return regionRepository.save(region);
	}

	@Transactional
	public Region actualizar(Long id, Region datos) {
		Region existente = buscarPorId(id);
		String nombre = datos.getNombre().trim();
		if (regionRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
			throw new ConflictoException("Ya existe otra región con el nombre " + nombre);
		}
		existente.setNombre(nombre);
		return regionRepository.save(existente);
	}

	@Transactional
	public void eliminar(Long id) {
		Region region = buscarPorId(id);
		if (comunaRepository.existsByRegionId(id)) {
			throw new ConflictoException("La región " + region.getNombre() + " tiene comunas y no se puede eliminar. Elimina primero sus comunas");
		}
		regionRepository.delete(region);
	}
}
