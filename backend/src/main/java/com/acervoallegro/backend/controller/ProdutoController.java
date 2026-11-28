package com.acervoallegro.backend.controller;

import com.acervoallegro.backend.model.Produto;
import com.acervoallegro.backend.service.ProdutoService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/produtos")
@CrossOrigin(origins = "http://localhost:4200")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Produto> listar(
            @RequestParam(required = false) String busca) {

        if (busca != null && !busca.isBlank()) {
            return service.pesquisar(busca.trim());
        }

        return service.listar();
    }

    @GetMapping("/{codigo}")
    public Produto buscar(@PathVariable Long codigo) {
        return service.buscarPorCodigo(codigo);
    }

    @GetMapping("/promocoes")
    public List<Produto> promocoes() {
        return service.listarPromocoes();
    }
}