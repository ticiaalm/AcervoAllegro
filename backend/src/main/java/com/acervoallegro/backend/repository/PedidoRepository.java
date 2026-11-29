package com.acervoallegro.backend.repository;

import com.acervoallegro.backend.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository
        extends JpaRepository<Pedido, Long> {

    List<Pedido> findByClienteIdOrderByDataDesc(Long clienteId);

    Optional<Pedido> findByIdAndClienteId(
        Long id,
        Long clienteId
    );
}