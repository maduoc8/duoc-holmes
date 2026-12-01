package com.duocholmes.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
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

	@Column(nullable = false, length = 150)
	private String titulo;

	@Column(nullable = false, length = 500)
	private String resumen;

	@Column(nullable = false, length = 60)
	private String tema;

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
	private List<BloqueBlog> bloques = new ArrayList<>();
}
