package com.acervoallegro.backend.service;

import com.acervoallegro.backend.model.Produto;
import com.acervoallegro.backend.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public List<Produto> listar() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "codigo"));
    }

    public Produto buscarPorCodigo(Long codigo) {
        return repository.findById(codigo)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
    }

    public List<Produto> pesquisar(String nome) {
        return repository.pesquisarSemAcentos(nome);
    }

    public List<Produto> listarPromocoes() {
        return repository.findByValorPromoGreaterThan(
            BigDecimal.ZERO
        );
    }
}