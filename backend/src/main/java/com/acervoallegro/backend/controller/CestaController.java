package com.acervoallegro.backend.controller;

import com.acervoallegro.backend.service.CestaService;
import com.acervoallegro.backend.dto.*;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/cesta")
public class CestaController {

    private final CestaService service;

    public CestaController(CestaService service) {
        this.service = service;
    }

    @GetMapping
    public CestaResponse listar(
        Authentication autenticacao
    ) {
        return service.listar(autenticacao.getName());
    }

    @PostMapping("/itens")
    public CestaResponse adicionar(
        Authentication autenticacao,
        @Valid @RequestBody AdicionarItemRequest dados
    ) {
        return service.adicionar(
            autenticacao.getName(),
            dados
        );
    }

    @PutMapping("/itens/{id}")
    public CestaResponse atualizar(
        Authentication autenticacao,
        @PathVariable Long id,
        @Valid @RequestBody AtualizarQuantidadeRequest dados
    ) {
        return service.atualizar(
            autenticacao.getName(),
            id,
            dados
        );
    }

    @DeleteMapping("/itens/{id}")
    public CestaResponse remover(
        Authentication autenticacao,
        @PathVariable Long id
    ) {
        return service.remover(
            autenticacao.getName(),
            id
        );
    }

    @DeleteMapping("/itens")
    public CestaResponse limpar(
        Authentication autenticacao
    ) {
        return service.limpar(autenticacao.getName());
    }
}