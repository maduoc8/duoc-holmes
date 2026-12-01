package com.duocholmes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI duocHolmesOpenApi() {
		return new OpenAPI().info(new Info()
				.title("API Duoc Holmes")
				.version("1.0")
				.description("API REST de la librería online Duoc Holmes (DSY1104): libros, usuarios, "
						+ "pedidos del carrito, categorías, países, idiomas, blogs, regiones/comunas, contacto y autenticación. "
						+ "Base de datos H2."));
	}
}
