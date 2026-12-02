package com.duocholmes.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "blogs")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter
@Setter
@NoArgsConstructor
public class Blog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "El título del artículo es obligatorio")
	@Size(max = 150, message = "El título no puede superar los 150 caracteres")
	@Column(nullable = false, length = 150)
	private String titulo;

	@NotBlank(message = "El resumen es obligatorio")
	@Size(max = 500, message = "El resumen no puede superar los 500 caracteres")
	@Column(nullable = false, length = 500)
	private String resumen;

	@NotBlank(message = "El tema es obligatorio")
	@Size(max = 60, message = "El tema no puede superar los 60 caracteres")
	@Column(nullable = false, length = 60)
	private String tema;

	@NotNull(message = "Los minutos de lectura son obligatorios")
	@Min(value = 1, message = "Los minutos de lectura deben ser al menos 1")
	@Column(nullable = false)
	private Integer minutosLectura;

	@Column(nullable = false)
	private LocalDate fechaPublicacion;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "libro_id")
	private Libro libro;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "bloques_blog", joinColumns = @JoinColumn(name = "blog_id"))
	@OrderColumn(name = "orden")
	private List<@Valid BloqueBlog> bloques = new ArrayList<>();
}
