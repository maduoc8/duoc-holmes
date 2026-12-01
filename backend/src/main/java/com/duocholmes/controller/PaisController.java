package com.duocholmes.controller;

import com.duocholmes.entity.Pais;
import com.duocholmes.service.PaisService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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
}
