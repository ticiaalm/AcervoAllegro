package com.acervoallegro.backend.service;

import com.acervoallegro.backend.dto.LoginRequest;
import com.acervoallegro.backend.dto.ClienteResponse;
import com.acervoallegro.backend.model.Cliente;
import com.acervoallegro.backend.repository.ClienteRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;

import java.util.Locale;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final ClienteRepository repository;
    private final SecurityContextRepository contextRepository;
    private final CsrfTokenRepository csrfRepository;

    public AuthService(
        AuthenticationManager authenticationManager,
        ClienteRepository repository,
        SecurityContextRepository contextRepository,
        CsrfTokenRepository csrfRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.repository = repository;
        this.contextRepository = contextRepository;
        this.csrfRepository = csrfRepository;
    }

    public ClienteResponse login(
        LoginRequest dados,
        HttpServletRequest request,
        HttpServletResponse response
    ) {

        String email = dados.email()
            .trim()
            .toLowerCase(Locale.ROOT);

        Authentication autenticacao;

        try {

            autenticacao = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    email,
                    dados.senha()
                )
            );

        } catch (BadCredentialsException erro) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "E-mail ou senha incorretos."
            );
        }

        request.getSession(true);
        request.changeSessionId();

        SecurityContext context =
            SecurityContextHolder.createEmptyContext();

        context.setAuthentication(autenticacao);

        SecurityContextHolder.setContext(context);

        contextRepository.saveContext(
            context,
            request,
            response
        );

        csrfRepository.saveToken(null, request, response);

        return buscarCliente(email);
    }

    public ClienteResponse buscarCliente(String email) {

        Cliente cliente = repository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Cliente não encontrado."
            ));

        return new ClienteResponse(
            cliente.getId(),
            cliente.getNome(),
            cliente.getEmail()
        );
    }
}