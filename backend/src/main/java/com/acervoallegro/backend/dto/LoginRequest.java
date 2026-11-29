package com.acervoallegro.backend.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(

    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "E-mail inválido.")
    String email,

    @NotBlank(message = "Informe sua senha.")
    String senha

) {}