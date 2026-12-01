package com.duocholmes.controller;

import com.duocholmes.config.TiendaProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tienda")
@RequiredArgsConstructor
public class TiendaController {

	private final TiendaProperties tiendaProperties;

	@GetMapping
	public TiendaProperties obtener() {
		return tiendaProperties;
	}
}
