package com.acervoallegro.backend.dto;

import com.acervoallegro.backend.model.Produto;
import java.math.BigDecimal;

public record ItemCestaResponse(
    Long id,
    Produto produto,
    Integer quantidade,
    BigDecimal valorUnitario,
    BigDecimal valorTotal
) {}