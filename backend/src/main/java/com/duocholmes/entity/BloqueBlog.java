package com.duocholmes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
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

	@Column(nullable = false, length = 20)
	private String tipo;

	@Column(nullable = false, length = 1000)
	private String texto;
}
