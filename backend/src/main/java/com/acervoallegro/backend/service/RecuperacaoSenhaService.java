package com.acervoallegro.backend.service;

import com.acervoallegro.backend.model.*;
import com.acervoallegro.backend.repository.*;
import com.acervoallegro.backend.dto.*;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Service
@Profile("dev")
public class RecuperacaoSenhaService {

    private final ClienteRepository clienteRepository;
    private final TokenRecuperacaoRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom random = new SecureRandom();

    public RecuperacaoSenhaService(
        ClienteRepository clienteRepository,
        TokenRecuperacaoRepository tokenRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.clienteRepository = clienteRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String solicitarRecuperacao(
        RecuperacaoSenhaRequest dados
    ) {

        String email = dados.email()
            .trim()
            .toLowerCase(Locale.ROOT);

        Cliente cliente = clienteRepository
            .buscarParaAtualizacao(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "E-mail não encontrado."
            ));

        // Remover tokens anteriores
        tokenRepository.deleteByClienteId(cliente.getId());
        tokenRepository.flush();

        // Gerar novo token
        String token = gerarToken();

        TokenRecuperacao recuperacao = new TokenRecuperacao();

        recuperacao.setCliente(cliente);
        recuperacao.setTokenHash(gerarHash(token));

        recuperacao.setExpiracao(
            LocalDateTime.now().plusMinutes(30)
        );

        recuperacao.setUtilizado(false);

        tokenRepository.save(recuperacao);

        return token;
    }

    @Transactional
    public void redefinirSenha(
        RedefinirSenhaRequest dados
    ) {

        String hash = gerarHash(dados.token());

        String email = tokenRepository
            .buscarEmailPorTokenHash(hash)
            .orElseThrow(this::tokenInvalido);

        Cliente cliente = clienteRepository
            .buscarParaAtualizacao(email)
            .orElseThrow(this::tokenInvalido);

        TokenRecuperacao recuperacao = tokenRepository
            .findByTokenHash(hash)
            .orElseThrow(this::tokenInvalido);

        // Verificar se o token ainda é válido
        if (
            recuperacao.isUtilizado() ||
            !recuperacao.getExpiracao()
                .isAfter(LocalDateTime.now())
        ) {
            throw tokenInvalido();
        }

        // Verificar o limite de bytes do BCrypt
        if (
            dados.novaSenha()
                .getBytes(StandardCharsets.UTF_8).length > 72
        ) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A senha excede o limite de 72 bytes."
            );
        }

        // Atualizar a senha com BCrypt
        cliente.setSenha(
            passwordEncoder.encode(dados.novaSenha())
        );

        clienteRepository.save(cliente);

        // Impedir que o token seja utilizado novamente
        recuperacao.setUtilizado(true);

        tokenRepository.save(recuperacao);
    }

    private String gerarToken() {

        byte[] bytes = new byte[32];

        random.nextBytes(bytes);

        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);
    }

    private String gerarHash(String token) {

        try {

            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                "Erro ao gerar o hash do token.", e
            );
        }
    }

    private ResponseStatusException tokenInvalido() {

        return new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Token inválido, expirado ou já utilizado."
        );
    }
}