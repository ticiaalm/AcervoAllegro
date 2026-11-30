package com.acervoallegro.backend.repository;

import com.acervoallegro.backend.model.TokenRecuperacao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TokenRecuperacaoRepository
        extends JpaRepository<TokenRecuperacao, Long> {

    Optional<TokenRecuperacao> findByTokenHash(String tokenHash);

    void deleteByClienteId(Long clienteId);

    @Query("""
        SELECT t.cliente.email
        FROM TokenRecuperacao t
        WHERE t.tokenHash = :hash
        """)
    Optional<String> buscarEmailPorTokenHash(
        @Param("hash") String hash
    );
}