package com.duocholmes.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categorias")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "El código de la categoría es obligatorio")
	@Size(max = 30, message = "El código no puede superar los 30 caracteres")
	@Pattern(regexp = "(?i)^[a-z0-9]+(-[a-z0-9]+)*$", message = "El código solo admite letras sin tildes, números y guiones. Ejemplo: novela-grafica")
	@Column(nullable = false, unique = true, length = 30)
	private String codigo;

	@NotBlank(message = "El nombre de la categoría es obligatorio")
	@Size(max = 60, message = "El nombre no puede superar los 60 caracteres")
	@Column(nullable = false, length = 60)
	private String nombre;

	@OneToMany(mappedBy = "categoria")
	@JsonIgnore
	private List<Libro> libros = new ArrayList<>();
}
