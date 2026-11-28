import { Component, ChangeDetectorRef, DestroyRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Produto } from '../model/produto';
import { ItemCesta } from '../model/item-cesta';
import { ActivatedRoute, Router } from '@angular/router';
import { ProdutoService } from '../services/produto';
import { switchMap, catchError, of } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
    imports: [CommonModule],
    selector: 'app-detalhe',
    styleUrl: './detalhe.css',
    templateUrl: './detalhe.html',
})
export class Detalhe {

    mensagem: string = "";
    obj: Produto = new Produto();
    carregando: boolean = false;

    private destroyRef = inject(DestroyRef);

    constructor(
        private route: ActivatedRoute,
        private router: Router,
        private produtoService: ProdutoService,
        private cdr: ChangeDetectorRef
    ) {}

    ngOnInit(): void {

        this.route.queryParams.pipe(

            switchMap(params => {

                const codigo = Number(params['codigo']);

                this.mensagem = "";
                this.obj = new Produto();
                this.carregando = true;

                if (!Number.isSafeInteger(codigo) || codigo <= 0) {

                    this.mensagem = "Produto não encontrado!";
                    return of(null);

                }

                return this.produtoService.buscarPorCodigo(codigo).pipe(

                    catchError(erro => {

                        this.mensagem = erro.status === 404
                            ? "Produto não encontrado!"
                            : "Não foi possível carregar o produto.";

                        console.error(erro);

                        return of(null);

                    })

                );

            }),

            takeUntilDestroyed(this.destroyRef)

        ).subscribe(produto => {

            if (produto != null) {
                this.obj = produto;
            }

            this.carregando = false;
            this.cdr.markForCheck();

        });

    }

    adicionarCesta(obj: Produto): void {

        let json = localStorage.getItem("cesta");
        let cesta: ItemCesta[] = [];

        if (json != null && json != undefined) {
            cesta = JSON.parse(json);
        }

        let item = cesta.find(i => i.produto.codigo === obj.codigo);

        if (item != undefined) {

            item.quantidade++;

            let valorUnitario = obj.valorPromo > 0
                ? obj.valorPromo
                : obj.valor;

            item.valorTotal = item.quantidade * valorUnitario;

        } else {

            item = new ItemCesta(obj);
            cesta.push(item);

        }

        localStorage.setItem("cesta", JSON.stringify(cesta));

        this.router.navigate(['/cesta']);

    }
}