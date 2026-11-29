package com.acervoallegro.backend.repository;

import com.acervoallegro.backend.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import java.math.BigDecimal;
import java.util.List;

public interface ProdutoRepository
    extends JpaRepository<Produto, Long> {

    @Query(value = """
        SELECT * FROM produtos
        WHERE strpos(
            unaccent(lower(nome)),
            unaccent(lower(:nome))
        ) > 0
        ORDER BY codigo
        """, nativeQuery = true)
    List<Produto> pesquisarSemAcentos(@Param("nome") String nome);
    List<Produto> findByValorPromoGreaterThan(BigDecimal valor);

    @Lock (LockModeType.PESSIMISTIC_WRITE)
    @Query ("SELECT p FROM Produto p WHERE p.codigo = :codigo")
    Optional<Produto> buscarParaCompra(
    @Param ("codigo") Long codigo
    );
}