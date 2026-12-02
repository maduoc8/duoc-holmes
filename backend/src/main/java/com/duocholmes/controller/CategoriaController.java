package com.duocholmes.controller;

import com.duocholmes.entity.Categoria;
import com.duocholmes.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@RequiredArgsConstructor
public class CategoriaController {

	private final CategoriaService categoriaService;

	@GetMapping
	public List<Categoria> listar() {
		return categoriaService.listar();
	}

	@GetMapping("/{id}")
	public Categoria obtener(@PathVariable Long id) {
		return categoriaService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Categoria> crear(@Valid @RequestBody Categoria categoria) {
		Categoria creada = categoriaService.crear(categoria);
		return ResponseEntity.created(URI.create("/api/categorias/" + creada.getId())).body(creada);
	}

	@PutMapping("/{id}")
	public Categoria actualizar(@PathVariable Long id, @Valid @RequestBody Categoria categoria) {
		return categoriaService.actualizar(id, categoria);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		categoriaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
