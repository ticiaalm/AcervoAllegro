import { Component, ChangeDetectorRef, DestroyRef, inject } from '@angular/core';
import { Produto } from '../model/produto';
import { CommonModule } from '@angular/common';
import { ItemCesta } from '../model/item-cesta';
import { ActivatedRoute, Router } from '@angular/router';
import { ProdutoService } from '../services/produto';
import { switchMap, catchError, of } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
    imports: [CommonModule],
    selector: 'app-vitrine',
    styleUrl: './vitrine.css',
    templateUrl: './vitrine.html',
})
export class Vitrine {

    listaExibida: Produto[] = [];

    buscaRealizada: boolean = false;
    termoBusca: string = '';

    carregando: boolean = false;
    mensagem: string = '';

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

                const busca = (params['busca'] || '').trim();

                this.carregando = true;
                this.mensagem = '';
                this.listaExibida = [];

                this.buscaRealizada = busca !== '';
                this.termoBusca = busca;

                const requisicao = this.buscaRealizada
                    ? this.produtoService.pesquisar(busca)
                    : this.produtoService.listar();

                return requisicao.pipe(
                    catchError(erro => {
                        console.error(erro);
                        this.mensagem = 'Não foi possível carregar os produtos.';
                        return of([]);
                    })
                );

            }),

            takeUntilDestroyed(this.destroyRef)

        ).subscribe(produtos => {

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