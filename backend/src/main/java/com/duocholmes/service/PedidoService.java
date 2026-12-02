package com.duocholmes.service;

import com.duocholmes.config.TiendaProperties;
import com.duocholmes.dto.PedidoActualizacionRequest;
import com.duocholmes.dto.PedidoRequest;
import com.duocholmes.entity.DetallePedido;
import com.duocholmes.entity.Libro;
import com.duocholmes.entity.Pedido;
import com.duocholmes.entity.Usuario;
import com.duocholmes.exception.ConflictoException;
import com.duocholmes.exception.RecursoNoEncontradoException;
import com.duocholmes.exception.SolicitudInvalidaException;
import com.duocholmes.repository.LibroRepository;
import com.duocholmes.repository.PedidoRepository;
import com.duocholmes.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PedidoService {

	private final PedidoRepository pedidoRepository;
	private final LibroRepository libroRepository;
	private final UsuarioRepository usuarioRepository;
	private final TiendaProperties tiendaProperties;

	@Transactional(readOnly = true)
	public List<Pedido> listar(Long usuarioId) {
		return usuarioId == null
				? pedidoRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
				: pedidoRepository.findByUsuarioIdOrderByIdDesc(usuarioId);
	}

	@Transactional(readOnly = true)
	public Pedido buscarPorId(Long id) {
		return pedidoRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Pedido", id));
	}

	@Transactional
	public Pedido crear(PedidoRequest solicitud) {
		Usuario usuario = usuarioRepository.findById(solicitud.usuarioId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Usuario", solicitud.usuarioId()));

		Map<Long, Integer> cantidades = new LinkedHashMap<>();
		for (PedidoRequest.Item item : solicitud.items()) {
			cantidades.merge(item.libroId(), item.cantidad(), Integer::sum);
		}

		Pedido pedido = new Pedido();
		pedido.setUsuario(usuario);
		pedido.setFecha(LocalDateTime.now());
		pedido.setEstado(Pedido.PAGADO);
		pedido.setDireccionDespacho(usuario.getDireccion());
		pedido.setTelefonoContacto(usuario.getTelefono());
		BigDecimal subtotal = BigDecimal.ZERO;

		for (Map.Entry<Long, Integer> linea : cantidades.entrySet()) {
			Libro libro = libroRepository.findById(linea.getKey())
					.orElseThrow(() -> new RecursoNoEncontradoException("Libro", linea.getKey()));
			int cantidad = linea.getValue();

			if (!libro.isPublicado()) {
				throw new SolicitudInvalidaException("El libro " + libro.getTitulo() + " ya no está a la venta");
			}
			if (cantidad > libro.getStock()) {
				throw new ConflictoException("No hay stock suficiente de " + libro.getTitulo()
						+ ": pediste " + cantidad + " y quedan " + libro.getStock());
			}

			libro.setStock(libro.getStock() - cantidad);

			DetallePedido detalle = new DetallePedido();
			detalle.setLibro(libro);
			detalle.setCantidad(cantidad);
			detalle.setPrecioUnitario(libro.getPrecio());
			detalle.setSubtotal(libro.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
			pedido.agregarDetalle(detalle);
			subtotal = subtotal.add(detalle.getSubtotal());
		}

		BigDecimal despacho = subtotal.signum() > 0 ? tiendaProperties.costoDespacho() : BigDecimal.ZERO;
		pedido.setSubtotal(subtotal);
		pedido.setDespacho(despacho);
		pedido.setTotal(subtotal.add(despacho));
		return pedidoRepository.save(pedido);
	}

	@Transactional
	public Pedido actualizar(Long id, PedidoActualizacionRequest datos) {
		Pedido pedido = buscarPorId(id);
		if (pedido.estaAnulado()) {
			throw new ConflictoException("El pedido " + id + " está anulado y ya no se puede modificar");
		}
		if (Pedido.ANULADO.equals(datos.estado())) {
			devolverStock(pedido);
		}
		pedido.setEstado(datos.estado());
		pedido.setDireccionDespacho(datos.direccionDespacho().trim());
		pedido.setTelefonoContacto(datos.telefonoContacto() == null || datos.telefonoContacto().isBlank()
				? null : datos.telefonoContacto().trim());
		return pedidoRepository.save(pedido);
	}

	@Transactional
	public void eliminar(Long id) {
		Pedido pedido = buscarPorId(id);
		if (!pedido.estaAnulado()) {
			devolverStock(pedido);
		}
		pedidoRepository.delete(pedido);
	}

	private static void devolverStock(Pedido pedido) {
		for (DetallePedido detalle : pedido.getDetalles()) {
			Libro libro = detalle.getLibro();
			libro.setStock(libro.getStock() + detalle.getCantidad());
		}
	}
}
