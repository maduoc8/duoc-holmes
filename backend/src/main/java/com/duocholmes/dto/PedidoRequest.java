package com.duocholmes.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoRequest(
		@NotNull(message = "Debe indicar el usuario que compra") Long usuarioId,
		@NotEmpty(message = "El carrito está vacío") List<@Valid @NotNull Item> items) {

	public record Item(
			@NotNull(message = "Falta el id del libro") Long libroId,
			@NotNull(message = "Falta la cantidad")
			@Min(value = 1, message = "La cantidad debe ser al menos 1") Integer cantidad) {
	}
}
