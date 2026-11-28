package com.acervoallegro.backend.repository;

import com.acervoallegro.backend.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}