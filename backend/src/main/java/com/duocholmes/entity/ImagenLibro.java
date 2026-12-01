package com.duocholmes.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "imagenes_libro")
@Getter
@Setter
@NoArgsConstructor
public class ImagenLibro {

	@Id
	private Long libroId;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@MapsId
	@JoinColumn(name = "libro_id")
	private Libro libro;

	@Lob
	@Column(nullable = false)
	private byte[] datos;

	@Column(nullable = false, length = 50)
	private String tipo;
}
