package com.duocholmes.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "comunas")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Comuna {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "El nombre de la comuna es obligatorio")
	@Size(max = 60, message = "El nombre no puede superar los 60 caracteres")
	@Column(nullable = false, length = 60)
	private String nombre;

	@NotNull(message = "Debe seleccionar la región: \"region\": {\"id\": ...}")
	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "region_id", nullable = false)
	private Region region;
}
