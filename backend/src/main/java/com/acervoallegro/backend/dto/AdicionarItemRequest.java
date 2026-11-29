package com.acervoallegro.backend.dto;

import jakarta.validation.constraints.*;

public record AdicionarItemRequest(

    @NotNull
    @Positive
    Long codigo,

    @NotNull
    @Min(value = 1, message = "A quantidade mínima é 1.")
    Integer quantidade

) {}