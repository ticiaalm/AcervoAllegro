package com.acervoallegro.backend.dto;

import jakarta.validation.constraints.*;

public record RecuperacaoSenhaRequest(

    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "Informe um e-mail válido.")
    String email

) {}