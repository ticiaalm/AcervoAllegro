package com.acervoallegro.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "itens_cesta",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"cliente_id", "produto_codigo"}
    )
)
@Getter
@Setter
@NoArgsConstructor
public class ItemCesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_codigo", nullable = false)
    private Produto produto;

    @Column(nullable = false)
    private Integer quantidade = 1;
}