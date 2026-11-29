package com.acervoallegro.backend.dto;

import jakarta.validation.constraints.*;

public record RedefinirSenhaRequest(

    @NotBlank(message = "Token de recuperação inválido.")
    @Size(max = 128)
    String token,

    @NotBlank(message = "Informe a nova senha.")
    @Size(min = 8, message = "A senha deve possuir pelo menos 8 caracteres.")
    String novaSenha

) {}