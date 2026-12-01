package com.duocholmes.controller;

import com.duocholmes.entity.ImagenLibro;
import com.duocholmes.entity.Libro;
import com.duocholmes.service.LibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

	private final LibroService libroService;

	@GetMapping
	public List<Libro> listar(@RequestParam(defaultValue = "false") boolean publicado,
			@RequestParam(required = false) String categoria,
			@RequestParam(required = false) Long pais,
			@RequestParam(required = false) Long idioma,
			@RequestParam(required = false) String autor,
			@RequestParam(required = false) String q) {
		return libroService.buscar(publicado, categoria, pais, idioma, autor, q);
	}

	@GetMapping("/autores")
	public List<String> autores(@RequestParam(defaultValue = "false") boolean publicado) {
		return libroService.listarAutores(publicado);
	}

	@GetMapping("/{id}")
	public Libro obtener(@PathVariable Long id) {
		return libroService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Libro> crear(@Valid @RequestBody Libro libro) {
		Libro creado = libroService.crear(libro);
		return ResponseEntity.created(URI.create("/api/libros/" + creado.getId())).body(creado);
	}

	@PutMapping("/{id}")
	public Libro actualizar(@PathVariable Long id, @Valid @RequestBody Libro libro) {
		return libroService.actualizar(id, libro);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		libroService.eliminar(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}/imagen")
	public ResponseEntity<byte[]> obtenerImagen(@PathVariable Long id) {
		ImagenLibro imagen = libroService.obtenerImagen(id);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(imagen.getTipo()))
				.body(imagen.getDatos());
	}

	@PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public Libro subirImagen(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo) throws IOException {
		return libroService.guardarImagen(id, archivo.getBytes(), archivo.getContentType());
	}

	@DeleteMapping("/{id}/imagen")
	public ResponseEntity<Void> eliminarImagen(@PathVariable Long id) {
		libroService.eliminarImagen(id);
		return ResponseEntity.noContent().build();
	}
}
