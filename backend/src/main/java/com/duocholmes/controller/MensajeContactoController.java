package com.duocholmes.controller;

import com.duocholmes.dto.MotivoContacto;
import com.duocholmes.entity.MensajeContacto;
import com.duocholmes.service.MensajeContactoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/mensajes")
@RequiredArgsConstructor
public class MensajeContactoController {

	private final MensajeContactoService mensajeService;

	@GetMapping
	public List<MensajeContacto> listar() {
		return mensajeService.listar();
	}

	@GetMapping("/motivos")
	public List<MotivoContacto> motivos() {
		return MotivoContacto.TODOS;
	}

	@GetMapping("/{id}")
	public MensajeContacto obtener(@PathVariable Long id) {
		return mensajeService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<MensajeContacto> crear(@Valid @RequestBody MensajeContacto mensaje) {
		MensajeContacto creado = mensajeService.crear(mensaje);
		return ResponseEntity.created(URI.create("/api/mensajes/" + creado.getId())).body(creado);
	}

	@PutMapping("/{id}")
	public MensajeContacto actualizar(@PathVariable Long id, @Valid @RequestBody MensajeContacto mensaje) {
		return mensajeService.actualizar(id, mensaje);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		mensajeService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
