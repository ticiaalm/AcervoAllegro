package com.acervoallegro.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record CestaResponse(
    List<ItemCestaResponse> itens,
    BigDecimal total
) {}