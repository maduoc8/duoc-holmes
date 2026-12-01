package com.duocholmes.repository;

import com.duocholmes.entity.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

	boolean existsByLibroId(Long libroId);
}
