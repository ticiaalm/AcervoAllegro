package com.acervoallegro.backend.controller;

import com.acervoallegro.backend.dto.LoginRequest;
import com.acervoallegro.backend.dto.ClienteResponse;
import com.acervoallegro.backend.service.AuthService;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {

        return Map.of(
            "token", token.getToken(),
            "headerName", token.getHeaderName()
        );
    }

    @PostMapping("/login")
    public ClienteResponse login(
        @Valid @RequestBody LoginRequest dados,
        HttpServletRequest request,
        HttpServletResponse response
    ) {

        return service.login(dados, request, response);
    }

    @GetMapping("/me")
    public ClienteResponse me(Authentication autenticacao) {

        return service.buscarCliente(
            autenticacao.getName()
        );
    }
}