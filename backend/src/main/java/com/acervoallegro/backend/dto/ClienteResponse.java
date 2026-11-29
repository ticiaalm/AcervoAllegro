package com.acervoallegro.backend.dto;

public record ClienteResponse(
    Long id,
    String nome,
    String email
) {}