package com.duocholmes.controller;

import com.duocholmes.dto.TipoUsuario;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipos-usuario")
public class TipoUsuarioController {

	@GetMapping
	public List<TipoUsuario> listar() {
		return TipoUsuario.TODOS;
	}
}
