package com.duocholmes.controller;

import com.duocholmes.entity.Pais;
import com.duocholmes.service.PaisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/paises")
@RequiredArgsConstructor
public class PaisController {

	private final PaisService paisService;

	@GetMapping
	public List<Pais> listar() {
		return paisService.listar();
	}

	@GetMapping("/{id}")
	public Pais obtener(@PathVariable Long id) {
		return paisService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Pais> crear(@Valid @RequestBody Pais pais) {
		Pais creado = paisService.crear(pais);
		return ResponseEntity.created(URI.create("/api/paises/" + creado.getId())).body(creado);
	}

	@PutMapping("/{id}")
	public Pais actualizar(@PathVariable Long id, @Valid @RequestBody Pais pais) {
		return paisService.actualizar(id, pais);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		paisService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
