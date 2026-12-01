package com.duocholmes.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "tienda")
public record TiendaProperties(
		String nombre,
		String direccion,
		String telefono,
		String correo,
		String horario,
		BigDecimal costoDespacho) {
}
