package com.duocholmes.dto;

import com.duocholmes.entity.Pedido;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PedidoActualizacionRequest(
		@NotBlank(message = "El estado del pedido es obligatorio")
		@Pattern(regexp = Pedido.ESTADOS, message = "El estado debe ser pagado, enviado, entregado o anulado") String estado,
		@NotBlank(message = "La dirección de despacho es obligatoria")
		@Size(max = 300, message = "La dirección de despacho no puede superar los 300 caracteres") String direccionDespacho,
		@Pattern(regexp = "^\\+569[0-9]{8}$", message = "Ingrese un teléfono válido, por ejemplo +56912345678") String telefonoContacto) {
}
