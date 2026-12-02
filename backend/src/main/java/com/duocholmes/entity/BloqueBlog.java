package com.duocholmes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BloqueBlog {

	@NotBlank(message = "El tipo de bloque es obligatorio")
	@Pattern(regexp = "parrafo|subtitulo|item", message = "El tipo de bloque debe ser parrafo, subtitulo o item")
	@Column(nullable = false, length = 20)
	private String tipo;

	@NotBlank(message = "El texto del bloque es obligatorio")
	@Size(max = 1000, message = "El texto del bloque no puede superar los 1000 caracteres")
	@Column(nullable = false, length = 1000)
	private String texto;
}
