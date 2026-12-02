package com.duocholmes.controller;

import com.duocholmes.entity.Comuna;
import com.duocholmes.entity.Region;
import com.duocholmes.service.RegionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/regiones")
@RequiredArgsConstructor
public class RegionController {

	private final RegionService regionService;

	@GetMapping
	public List<Region> listar() {
		return regionService.listar();
	}

	@GetMapping("/{id}")
	public Region obtener(@PathVariable Long id) {
		return regionService.buscarPorId(id);
	}

	@GetMapping("/{id}/comunas")
	public List<Comuna> comunas(@PathVariable Long id) {
		return regionService.listarComunas(id);
	}

	@PostMapping
	public ResponseEntity<Region> crear(@Valid @RequestBody Region region) {
		Region creada = regionService.crear(region);
		return ResponseEntity.created(URI.create("/api/regiones/" + creada.getId())).body(creada);
	}

	@PutMapping("/{id}")
	public Region actualizar(@PathVariable Long id, @Valid @RequestBody Region region) {
		return regionService.actualizar(id, region);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		regionService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
