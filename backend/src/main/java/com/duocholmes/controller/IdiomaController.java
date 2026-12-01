package com.duocholmes.controller;

import com.duocholmes.entity.Idioma;
import com.duocholmes.service.IdiomaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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
}
