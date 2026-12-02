package com.duocholmes.service;

import com.duocholmes.entity.Comuna;
import com.duocholmes.entity.Region;
import com.duocholmes.exception.ConflictoException;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.exception.SolicitudInvalidaException;
import com.duocholmes.repository.ComunaRepository;
import com.duocholmes.repository.RegionRepository;
import com.duocholmes.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComunaService {

	private final ComunaRepository comunaRepository;
	private final RegionRepository regionRepository;
	private final UsuarioRepository usuarioRepository;

	@Transactional(readOnly = true)
	public List<Comuna> listar() {
		return comunaRepository.findAll(Sort.by("region.id").and(Sort.by("nombre")));
	}

	@Transactional(readOnly = true)
	public Comuna buscarPorId(Long id) {
		return comunaRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Comuna", id));
	}

	@Transactional
	public Comuna crear(Comuna comuna) {
		comuna.setId(null);
		comuna.setNombre(comuna.getNombre().trim());
		comuna.setRegion(regionExistente(comuna.getRegion()));
		if (comunaRepository.existsByNombreIgnoreCaseAndRegionId(comuna.getNombre(), comuna.getRegion().getId())) {
			throw new ConflictoException("Ya existe la comuna " + comuna.getNombre() + " en la región " + comuna.getRegion().getNombre());
		}
		return comunaRepository.save(comuna);
	}

	@Transactional
	public Comuna actualizar(Long id, Comuna datos) {
		Comuna existente = buscarPorId(id);
		String nombre = datos.getNombre().trim();
		Region region = regionExistente(datos.getRegion());
		if (comunaRepository.existsByNombreIgnoreCaseAndRegionIdAndIdNot(nombre, region.getId(), id)) {
			throw new ConflictoException("Ya existe otra comuna " + nombre + " en la región " + region.getNombre());
		}
		existente.setNombre(nombre);
		existente.setRegion(region);
		return comunaRepository.save(existente);
	}

	@Transactional
	public void eliminar(Long id) {
		Comuna comuna = buscarPorId(id);
		if (usuarioRepository.existsByComunaId(id)) {
			throw new ConflictoException("La comuna " + comuna.getNombre() + " tiene usuarios registrados y no se puede eliminar");
		}
		comunaRepository.delete(comuna);
	}

	private Region regionExistente(Region referencia) {
		if (referencia == null || referencia.getId() == null) {
			throw new SolicitudInvalidaException("Debe indicar la región de la comuna: \"region\": {\"id\": ...}");
		}
		return regionRepository.findById(referencia.getId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Región", referencia.getId()));
	}
}
