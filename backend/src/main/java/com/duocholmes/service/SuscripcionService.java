package com.duocholmes.service;

import com.duocholmes.entity.Suscripcion;
import com.duocholmes.exception.ConflictoException;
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
}
