package com.acervoallegro.backend.controller;

import com.acervoallegro.backend.dto.CadastroRequest;
import com.acervoallegro.backend.service.ClienteService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.Map;

@RestController
@RequestMapping("/clientes")
@CrossOrigin(origins = "http://localhost:4200")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> cadastrar(
        @Valid @RequestBody CadastroRequest dados
    ) {

        service.cadastrar(dados);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(Map.of(
                "mensagem",
                "Cliente cadastrado com sucesso!"
            ));
    }
}