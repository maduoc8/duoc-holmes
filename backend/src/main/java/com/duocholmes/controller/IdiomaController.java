package com.duocholmes.controller;

import com.duocholmes.entity.Idioma;
import com.duocholmes.service.IdiomaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/idiomas")
@RequiredArgsConstructor
public class IdiomaController {

	private final IdiomaService idiomaService;

	@GetMapping
	public List<Idioma> listar() {
		return idiomaService.listar();
	}

	@GetMapping("/{id}")
	public Idioma obtener(@PathVariable Long id) {
		return idiomaService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Idioma> crear(@Valid @RequestBody Idioma idioma) {
		Idioma creado = idiomaService.crear(idioma);
		return ResponseEntity.created(URI.create("/api/idiomas/" + creado.getId())).body(creado);
	}

	@PutMapping("/{id}")
	public Idioma actualizar(@PathVariable Long id, @Valid @RequestBody Idioma idioma) {
		return idiomaService.actualizar(id, idioma);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		idiomaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
