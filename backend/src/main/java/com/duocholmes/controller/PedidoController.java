package com.duocholmes.controller;

import com.duocholmes.dto.PedidoActualizacionRequest;
import com.duocholmes.dto.PedidoRequest;
import com.duocholmes.entity.Pedido;
import com.duocholmes.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

	private final PedidoService pedidoService;

	@GetMapping
	public List<Pedido> listar(@RequestParam(required = false) Long usuarioId) {
		return pedidoService.listar(usuarioId);
	}

	@GetMapping("/{id}")
	public Pedido obtener(@PathVariable Long id) {
		return pedidoService.buscarPorId(id);
	}

	@PostMapping
	public ResponseEntity<Pedido> crear(@Valid @RequestBody PedidoRequest solicitud) {
		Pedido creado = pedidoService.crear(solicitud);
		return ResponseEntity.created(URI.create("/api/pedidos/" + creado.getId())).body(creado);
	}

	@PutMapping("/{id}")
	public Pedido actualizar(@PathVariable Long id, @Valid @RequestBody PedidoActualizacionRequest solicitud) {
		return pedidoService.actualizar(id, solicitud);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		pedidoService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
