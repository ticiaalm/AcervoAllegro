package com.acervoallegro.backend.service;

import com.acervoallegro.backend.model.Cliente;
import com.acervoallegro.backend.repository.ClienteRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.*;

import java.util.Locale;

@Service
public class ClienteDetailsService implements UserDetailsService {

    private final ClienteRepository repository;

    public ClienteDetailsService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        String emailNormalizado = email
            .trim()
            .toLowerCase(Locale.ROOT);

        Cliente cliente = repository.findByEmail(emailNormalizado)
            .orElseThrow(() ->
                new UsernameNotFoundException("Cliente não encontrado.")
            );

        return User.builder()
            .username(cliente.getEmail())
            .password(cliente.getSenha())
            .roles("CLIENTE")
            .build();
    }
}