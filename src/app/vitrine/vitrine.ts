import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { switchMap, catchError, of } from 'rxjs';

import { Produto } from '../model/produto';
import { ProdutoService } from '../services/produto';
import { CestaService } from '../services/cesta';

@Component({
    imports: [CommonModule],
    selector: 'app-vitrine',
    styleUrl: './vitrine.css',
    templateUrl: './vitrine.html',
})
export class Vitrine {

    lista: Produto[] = [];
    listaExibida: Produto[] = [];

    termoBusca: string = '';
    buscaRealizada: boolean = false;

    mensagem: string = '';
    carregando: boolean = true;
    adicionando: boolean = false;

    constructor(
        private route: ActivatedRoute,
        private router: Router,
        private produtoService: ProdutoService,
        private cdr: ChangeDetectorRef,
        private cestaService: CestaService
    ) {

        this.route.queryParams.pipe(

            switchMap(params => {

                this.carregando = true;
                this.mensagem = '';

                this.termoBusca = (params['busca'] || '').trim();

                this.buscaRealizada = this.termoBusca !== '';

                const requisicao = this.buscaRealizada
                    ? this.produtoService.pesquisar(this.termoBusca)
                    : this.produtoService.listar();

                return requisicao.pipe(

                    catchError(erro => {

                        this.mensagem =
                            erro.error?.mensagem ||
                            'Não foi possível carregar os produtos.';

                        return of([]);

                    })

                );

            }),

            takeUntilDestroyed()

        ).subscribe(produtos => {

            this.lista = produtos;
            this.listaExibida = produtos;
            this.carregando = false;

            this.cdr.markForCheck();

        });
    }

    mostrarDetalhe(obj: Produto): void {

        this.router.navigate(['/detalhe'], {
            queryParams: {
                codigo: obj.codigo
            }
        });

    }

    adicionarCesta(obj: Produto): void {

        if (this.adicionando || obj.estoque <= 0) {
            return;
        }

        this.adicionando = true;

        this.cestaService.adicionar(obj.codigo, 1).subscribe({

            next: () => {

                this.adicionando = false;
                this.cdr.markForCheck();

                this.router.navigate(['/cesta']);

            },

            error: (erro) => {

                this.adicionando = false;
                this.cdr.markForCheck();

                if (erro.status === 401) {

                    alert('Faça login para adicionar produtos à cesta.');

                    this.router.navigate(['/login']);

                } else {

                    alert(
                        erro.error?.mensagem ||
                        'Não foi possível adicionar o produto.'
                    );

                }

            }

        });

    }

}