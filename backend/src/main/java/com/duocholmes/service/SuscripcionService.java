package com.duocholmes.service;

import com.duocholmes.entity.Suscripcion;
import com.duocholmes.exception.ConflictoException;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.repository.SuscripcionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SuscripcionService {

	private final SuscripcionRepository suscripcionRepository;

	@Transactional(readOnly = true)
	public List<Suscripcion> listar() {
		return suscripcionRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
	}

	@Transactional(readOnly = true)
	public Suscripcion buscarPorId(Long id) {
		return suscripcionRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Suscripción", id));
	}

	@Transactional
	public Suscripcion suscribir(Suscripcion suscripcion) {
		suscripcion.setId(null);
		suscripcion.setCorreo(suscripcion.getCorreo().trim().toLowerCase());
		if (suscripcionRepository.existsByCorreoIgnoreCase(suscripcion.getCorreo())) {
			throw new ConflictoException("El correo " + suscripcion.getCorreo() + " ya está suscrito");
		}
		suscripcion.setFechaSuscripcion(LocalDateTime.now());
		return suscripcionRepository.save(suscripcion);
	}

	@Transactional
	public Suscripcion actualizar(Long id, Suscripcion datos) {
		Suscripcion existente = buscarPorId(id);
		String correo = datos.getCorreo().trim().toLowerCase();
		if (suscripcionRepository.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
			throw new ConflictoException("El correo " + correo + " ya está suscrito");
		}
		existente.setCorreo(correo);
		return suscripcionRepository.save(existente);
	}

	@Transactional
	public void eliminar(Long id) {
		suscripcionRepository.delete(buscarPorId(id));
	}
}
