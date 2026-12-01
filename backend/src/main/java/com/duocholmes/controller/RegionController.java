package com.duocholmes.controller;

import com.duocholmes.entity.Comuna;
import com.duocholmes.entity.Region;
import com.duocholmes.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

	@GetMapping("/{id}/comunas")
	public List<Comuna> comunas(@PathVariable Long id) {
		return regionService.listarComunas(id);
	}
}
