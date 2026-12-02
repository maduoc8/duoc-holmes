package com.duocholmes.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter
@Setter
@NoArgsConstructor
public class Pedido {

	public static final String PAGADO = "pagado";
	public static final String ANULADO = "anulado";
	public static final String ESTADOS = "pagado|enviado|entregado|anulado";

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false)
	private Usuario usuario;

	@Column(nullable = false)
	private LocalDateTime fecha;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal subtotal;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal despacho;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal total;

	@ColumnDefault("'pagado'")
	@Column(nullable = false, length = 20)
	private String estado = PAGADO;

	@Column(length = 300)
	private String direccionDespacho;

	@Column(length = 15)
	private String telefonoContacto;

	@OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("id")
	private List<DetallePedido> detalles = new ArrayList<>();

	public void agregarDetalle(DetallePedido detalle) {
		detalle.setPedido(this);
		detalles.add(detalle);
	}

	public boolean estaAnulado() {
		return ANULADO.equals(estado);
	}
}
