package com.acervoallegro.backend.dto;

import java.math.BigDecimal;

public record ItemPedidoResponse(

    Long codigo,
    String nome,
    Integer quantidade,
    BigDecimal valorUnitario,
    BigDecimal valorTotal

) {}