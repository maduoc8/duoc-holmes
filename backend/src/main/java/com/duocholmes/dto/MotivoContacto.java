package com.duocholmes.dto;

import java.util.List;

public record MotivoContacto(String codigo, String nombre) {

	public static final List<MotivoContacto> TODOS = List.of(
			new MotivoContacto("consulta", "Consulta general"),
			new MotivoContacto("pedido", "Estado de un pedido"),
			new MotivoContacto("encargo", "Encargar un libro"),
			new MotivoContacto("reclamo", "Reclamo"),
			new MotivoContacto("sugerencia", "Sugerencia"));
}
