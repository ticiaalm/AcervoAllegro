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
    selector: 'app-detalhe',
    styleUrl: './detalhe.css',
    templateUrl: './detalhe.html',
})
export class Detalhe {

    produto: Produto = new Produto();

    carregando: boolean = true;
    adicionando: boolean = false;
    mensagem: string = '';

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

                const codigo = Number(params['codigo']);

                if (!codigo) {
                    this.mensagem = 'Produto não encontrado.';
                    return of(null);
                }

                return this.produtoService.buscarPorCodigo(codigo).pipe(

                    catchError(erro => {

                        this.mensagem =
                            erro.error?.mensagem ||
                            'Produto não encontrado.';

                        return of(null);

                    })

                );

            }),

            takeUntilDestroyed()

        ).subscribe(produto => {

            this.produto = produto ?? new Produto();

            this.carregando = false;
            this.cdr.markForCheck();

        });
    }

    adicionarCesta(obj: Produto): void {

        if (this.adicionando || !obj.codigo || obj.estoque <= 0) {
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