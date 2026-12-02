package com.duocholmes.controller;

import com.duocholmes.entity.Comuna;
import com.duocholmes.service.ComunaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/comunas")
@RequiredArgsConstructor
public class ComunaController {

	private final ComunaService comunaService;

	@GetMapping
	public List<Comuna> listar() {
		return comunaService.listar();
	}

	@GetMapping("/{id}")
	public Comuna obtener(@PathVariable Long id) {
		return comunaService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Comuna> crear(@Valid @RequestBody Comuna comuna) {
		Comuna creada = comunaService.crear(comuna);
		return ResponseEntity.created(URI.create("/api/comunas/" + creada.getId())).body(creada);
	}

	@PutMapping("/{id}")
	public Comuna actualizar(@PathVariable Long id, @Valid @RequestBody Comuna comuna) {
		return comunaService.actualizar(id, comuna);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		comunaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
