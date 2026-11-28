package com.acervoallegro.backend.service;

import com.acervoallegro.backend.model.Cliente;
import com.acervoallegro.backend.repository.ClienteRepository;
import com.acervoallegro.backend.dto.CadastroRequest;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class ClienteService {

    private final ClienteRepository repository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(
        ClienteRepository repository,
        PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public void cadastrar(CadastroRequest dados) {

        String email = dados.email()
            .trim()
            .toLowerCase(Locale.ROOT);

        String cpf = dados.cpf();
        String telefone = dados.telefone();

        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este e-mail já está cadastrado."
            );
        }

        if (repository.existsByCpf(cpf)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este CPF já está cadastrado."
            );
        }

        if (dados.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A senha ultrapassa o tamanho permitido."
            );
        }

        Cliente cliente = new Cliente();

        cliente.setNome(dados.nome().trim());
        cliente.setEmail(email);
        cliente.setCpf(cpf);
        cliente.setTelefone(telefone);

        cliente.setSenha(
            passwordEncoder.encode(dados.senha())
        );

        try {
            repository.saveAndFlush(cliente);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Não foi possível cadastrar. Verifique se os dados já existem."
            );
        }
    }
}