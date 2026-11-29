package com.acervoallegro.backend.service;

import com.acervoallegro.backend.model.*;
import com.acervoallegro.backend.repository.*;
import com.acervoallegro.backend.dto.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CestaService {

    private final ItemCestaRepository cestaRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public CestaService(
        ItemCestaRepository cestaRepository,
        ClienteRepository clienteRepository,
        ProdutoRepository produtoRepository
    ) {
        this.cestaRepository = cestaRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    private Cliente buscarCliente(String email) {
        return clienteRepository.buscarParaAtualizacao(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Cliente não autenticado."
            ));
    }

    // Consultar a cesta
    public CestaResponse listar(String email) {

        Cliente cliente = buscarCliente(email);

        return montarCesta(cliente);
    }

    // Adicionar um produto
    public CestaResponse adicionar(
        String email,
        AdicionarItemRequest dados
    ) {

        Cliente cliente = buscarCliente(email);

        Produto produto = produtoRepository
            .findById(dados.codigo())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Produto não encontrado."
            ));

        ItemCesta item = cestaRepository
            .findByClienteIdAndProdutoCodigo(
                cliente.getId(),
                produto.getCodigo()
            )
            .orElse(null);

        int quantidadeAtual = item == null
            ? 0
            : item.getQuantidade();

        long novaQuantidade =
            (long) quantidadeAtual + dados.quantidade();

        if (novaQuantidade > produto.getEstoque()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Quantidade solicitada indisponível em estoque."
            );
        }

        if (item == null) {

            item = new ItemCesta();

            item.setCliente(cliente);
            item.setProduto(produto);
        }

        item.setQuantidade((int) novaQuantidade);

        cestaRepository.save(item);

        return montarCesta(cliente);
    }

    // Atualizar a quantidade de um item
    public CestaResponse atualizar(
        String email,
        Long id,
        AtualizarQuantidadeRequest dados
    ) {

        Cliente cliente = buscarCliente(email);

        ItemCesta item = buscarItem(id, cliente);

        validarEstoque(
            item.getProduto(),
            dados.quantidade()
        );

        item.setQuantidade(dados.quantidade());

        cestaRepository.save(item);

        return montarCesta(cliente);
    }

    // Remover um item
    public CestaResponse remover(String email, Long id) {

        Cliente cliente = buscarCliente(email);

        ItemCesta item = buscarItem(id, cliente);

        cestaRepository.delete(item);

        return montarCesta(cliente);
    }

    // Limpar todos os itens
    public CestaResponse limpar(String email) {

        Cliente cliente = buscarCliente(email);

        cestaRepository.deleteByClienteId(cliente.getId());

        return montarCesta(cliente);
    }

    private ItemCesta buscarItem(Long id, Cliente cliente) {

        return cestaRepository
            .findByIdAndClienteId(id, cliente.getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Item não encontrado na cesta."
            ));
    }

    private void validarEstoque(
        Produto produto,
        int quantidade
    ) {

        if (quantidade < 1) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A quantidade mínima é 1."
            );
        }

        if (quantidade > produto.getEstoque()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Quantidade solicitada indisponível em estoque."
            );
        }
    }

    private CestaResponse montarCesta(Cliente cliente) {

        List<ItemCestaResponse> itens = cestaRepository
            .findByClienteIdOrderByIdAsc(cliente.getId())
            .stream()
            .map(this::converterItem)
            .toList();

        BigDecimal total = itens.stream()
            .map(ItemCestaResponse::valorTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CestaResponse(itens, total);
    }

    private ItemCestaResponse converterItem(ItemCesta item) {

        Produto produto = item.getProduto();

        BigDecimal valorUnitario =
            produto.getValorPromo()
                .compareTo(BigDecimal.ZERO) > 0

            ? produto.getValorPromo()
            : produto.getValor();

        BigDecimal valorTotal = valorUnitario.multiply(
            BigDecimal.valueOf(item.getQuantidade())
        );

        return new ItemCestaResponse(
            item.getId(),
            produto,
            item.getQuantidade(),
            valorUnitario,
            valorTotal
        );
    }
}