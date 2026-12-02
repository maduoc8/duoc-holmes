package com.duocholmes.controller;

import com.duocholmes.entity.Blog;
import com.duocholmes.service.BlogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {

	private final BlogService blogService;

	@GetMapping
	public List<Blog> listar() {
		return blogService.listar();
	}

	@GetMapping("/{id}")
	public Blog obtener(@PathVariable Long id) {
		return blogService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Blog> crear(@Valid @RequestBody Blog blog) {
		Blog creado = blogService.crear(blog);
		return ResponseEntity.created(URI.create("/api/blogs/" + creado.getId())).body(creado);
	}

	@PutMapping("/{id}")
	public Blog actualizar(@PathVariable Long id, @Valid @RequestBody Blog blog) {
		return blogService.actualizar(id, blog);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		blogService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
