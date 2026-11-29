package com.acervoallegro.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(

    Long id,
    LocalDateTime data,
    String status,
    BigDecimal total,
    List<ItemPedidoResponse> itens

) {}