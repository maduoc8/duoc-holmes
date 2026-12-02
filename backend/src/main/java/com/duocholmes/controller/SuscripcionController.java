package com.duocholmes.controller;

import com.duocholmes.entity.Suscripcion;
import com.duocholmes.service.SuscripcionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/suscripciones")
@RequiredArgsConstructor
public class SuscripcionController {

	private final SuscripcionService suscripcionService;

	@GetMapping
	public List<Suscripcion> listar() {
		return suscripcionService.listar();
	}

	@GetMapping("/{id}")
	public Suscripcion obtener(@PathVariable Long id) {
		return suscripcionService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Suscripcion> suscribir(@Valid @RequestBody Suscripcion suscripcion) {
		Suscripcion creada = suscripcionService.suscribir(suscripcion);
		return ResponseEntity.created(URI.create("/api/suscripciones/" + creada.getId())).body(creada);
	}

	@PutMapping("/{id}")
	public Suscripcion actualizar(@PathVariable Long id, @Valid @RequestBody Suscripcion suscripcion) {
		return suscripcionService.actualizar(id, suscripcion);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		suscripcionService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
