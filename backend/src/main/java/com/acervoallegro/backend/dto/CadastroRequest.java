package com.acervoallegro.backend.dto;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.br.CPF;

public record CadastroRequest(

    @NotBlank(message = "Informe seu nome.")
    @Size(max = 255)
    String nome,

    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "E-mail inválido.")
    @Size(max = 255)
    String email,

    @NotBlank(message = "Informe sua senha.")
    @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres.")
    String senha,

    @NotBlank(message = "Informe seu CPF.")
    @CPF(message = "CPF inválido.")
    @Pattern(regexp = "[0-9]{11}", message = "Informe os 11 dígitos do CPF.")
    String cpf,

    @NotBlank(message = "Informe seu telefone.")
    @Pattern(regexp = "[0-9]{11}", message = "Telefone inválido.")
    String telefone

) {}