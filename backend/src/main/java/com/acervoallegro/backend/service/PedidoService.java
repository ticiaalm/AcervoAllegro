package com.acervoallegro.backend.service;

import com.acervoallegro.backend.model.*;
import com.acervoallegro.backend.repository.*;
import com.acervoallegro.backend.dto.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final ItemCestaRepository cestaRepository;

    public PedidoService(
        PedidoRepository pedidoRepository,
        ClienteRepository clienteRepository,
        ProdutoRepository produtoRepository,
        ItemCestaRepository cestaRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.cestaRepository = cestaRepository;
    }

    @Transactional
    public PedidoResponse finalizarCompra(String email) {

        // Identificar e bloquear o cliente
        Cliente cliente = clienteRepository
            .buscarParaAtualizacao(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Cliente não autenticado."
            ));

        // Consultar os itens da cesta
        List<ItemCesta> cesta = cestaRepository
            .findByClienteIdOrderByIdAsc(cliente.getId())
            .stream()
            .sorted(Comparator.comparing(
                item -> item.getProduto().getCodigo()
            ))
            .toList();

        // Verificar se a cesta está vazia
        if (cesta.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A cesta está vazia."
            );
        }

        // Criar o pedido
        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);
        pedido.setData(LocalDateTime.now());
        pedido.setStatus("CONCLUIDO");

        BigDecimal total = BigDecimal.ZERO;

        // Percorrer todos os produtos da cesta
        for (ItemCesta itemCesta : cesta) {

            Long codigo = itemCesta.getProduto().getCodigo();

            Produto produto = produtoRepository
                .buscarParaCompra(codigo)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Produto não encontrado."
                ));

            int quantidade = itemCesta.getQuantidade();

            // Validar novamente o estoque
            if (quantidade < 1 || quantidade > produto.getEstoque()) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Estoque insuficiente para: " + produto.getNome()
                );
            }

            // Obter o preço atual
            BigDecimal valorUnitario =
                produto.getValorPromo() != null &&
                produto.getValorPromo()
                    .compareTo(BigDecimal.ZERO) > 0

                ? produto.getValorPromo()
                : produto.getValor();

            // Calcular o subtotal
            BigDecimal valorTotal = valorUnitario.multiply(
                BigDecimal.valueOf(quantidade)
            );

            // Criar o item do pedido
            ItemPedido itemPedido = new ItemPedido();

            itemPedido.setProduto(produto);
            itemPedido.setNomeProduto(produto.getNome());
            itemPedido.setQuantidade(quantidade);
            itemPedido.setValorUnitario(valorUnitario);
            itemPedido.setValorTotal(valorTotal);

            // Associar o item ao pedido
            pedido.adicionarItem(itemPedido);

            // Descontar a quantidade comprada do estoque
            produto.setEstoque(
                produto.getEstoque() - quantidade
            );

            produtoRepository.save(produto);

            // Somar o subtotal ao total da compra
            total = total.add(valorTotal);
        }

        pedido.setTotal(total);

        // Salvar o pedido e seus itens
        Pedido salvo = pedidoRepository.save(pedido);

        // Limpar a cesta do cliente
        cestaRepository.deleteByClienteId(cliente.getId());

        // Retornar os dados do pedido
        return converterPedido(salvo);
    }

    // Consultar todos os pedidos do cliente
    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(String email) {

        Cliente cliente = buscarCliente(email);

        return pedidoRepository
            .findByClienteIdOrderByDataDesc(cliente.getId())
            .stream()
            .map(this::converterPedido)
            .toList();
    }

    // Consultar um pedido específico
    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(String email, Long id) {

        Cliente cliente = buscarCliente(email);

        Pedido pedido = pedidoRepository
            .findByIdAndClienteId(id, cliente.getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Pedido não encontrado."
            ));

        return converterPedido(pedido);
    }

    private Cliente buscarCliente(String email) {

        return clienteRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Cliente não autenticado."
            ));
    }

    // Converter a entidade Pedido em DTO
    private PedidoResponse converterPedido(Pedido pedido) {

        List<ItemPedidoResponse> itens = pedido.getItens()
            .stream()
            .map(item -> new ItemPedidoResponse(
                item.getProduto().getCodigo(),
                item.getNomeProduto(),
                item.getQuantidade(),
                item.getValorUnitario(),
                item.getValorTotal()
            ))
            .toList();

        return new PedidoResponse(
            pedido.getId(),
            pedido.getData(),
            pedido.getStatus(),
            pedido.getTotal(),
            itens
        );
    }
}