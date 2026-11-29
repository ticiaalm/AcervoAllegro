package com.acervoallegro.backend.repository;

import com.acervoallegro.backend.model.ItemCesta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemCestaRepository
        extends JpaRepository<ItemCesta, Long> {

    List<ItemCesta> findByClienteIdOrderByIdAsc(Long clienteId);

    Optional<ItemCesta> findByClienteIdAndProdutoCodigo(
        Long clienteId,
        Long codigo
    );

    Optional<ItemCesta> findByIdAndClienteId(
        Long id,
        Long clienteId
    );

    void deleteByClienteId(Long clienteId);
}