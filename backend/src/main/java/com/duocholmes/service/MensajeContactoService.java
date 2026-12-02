package com.duocholmes.service;

import com.duocholmes.entity.MensajeContacto;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.repository.MensajeContactoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MensajeContactoService {

	private final MensajeContactoRepository mensajeRepository;

	@Transactional(readOnly = true)
	public List<MensajeContacto> listar() {
		return mensajeRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaEnvio"));
	}

	@Transactional(readOnly = true)
	public MensajeContacto buscarPorId(Long id) {
		return mensajeRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Mensaje de contacto", id));
	}

	@Transactional
	public MensajeContacto crear(MensajeContacto mensaje) {
		mensaje.setId(null);
		mensaje.setFechaEnvio(LocalDateTime.now());
		return mensajeRepository.save(mensaje);
	}

	@Transactional
	public MensajeContacto actualizar(Long id, MensajeContacto datos) {
		MensajeContacto existente = buscarPorId(id);
		existente.setNombre(datos.getNombre());
		existente.setCorreo(datos.getCorreo());
		existente.setMotivo(datos.getMotivo());
		existente.setComentario(datos.getComentario());
		return mensajeRepository.save(existente);
	}

	@Transactional
	public void eliminar(Long id) {
		mensajeRepository.delete(buscarPorId(id));
	}
}
