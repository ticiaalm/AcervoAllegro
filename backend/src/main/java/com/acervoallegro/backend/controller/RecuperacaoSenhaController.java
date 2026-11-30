package com.acervoallegro.backend.controller;

import com.acervoallegro.backend.dto.*;
import com.acervoallegro.backend.service.RecuperacaoSenhaService;

import jakarta.validation.Valid;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@Profile("dev")
public class RecuperacaoSenhaController {

    private final RecuperacaoSenhaService service;

    public RecuperacaoSenhaController(
        RecuperacaoSenhaService service
    ) {
        this.service = service;
    }

    @PostMapping("/esqueci-senha")
    public Map<String, String> recuperarSenha(
        @Valid @RequestBody RecuperacaoSenhaRequest dados
    ) {

        String token = service.solicitarRecuperacao(dados);

        return Map.of("token", token);
    }

    @PostMapping("/redefinir-senha")
    public Map<String, String> redefinirSenha(
        @Valid @RequestBody RedefinirSenhaRequest dados
    ) {

        service.redefinirSenha(dados);

        return Map.of(
            "mensagem",
            "Senha redefinida com sucesso!"
        );
    }
}