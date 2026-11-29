package com.acervoallegro.backend.controller;

import com.acervoallegro.backend.service.PedidoService;
import com.acervoallegro.backend.dto.PedidoResponse;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse finalizarCompra(
        Authentication autenticacao
    ) {
        return service.finalizarCompra(
            autenticacao.getName()
        );
    }

    @GetMapping
    public List<PedidoResponse> listar(
        Authentication autenticacao
    ) {
        return service.listar(
            autenticacao.getName()
        );
    }

    @GetMapping("/{id}")
    public PedidoResponse buscarPorId(
        Authentication autenticacao,
        @PathVariable Long id
    ) {
        return service.buscarPorId(
            autenticacao.getName(),
            id
        );
    }
}