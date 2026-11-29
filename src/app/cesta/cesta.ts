import { Component, Inject, PLATFORM_ID, ChangeDetectorRef } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { ItemCesta } from '../model/item-cesta';
import { Pedido } from '../model/pedido';
import { CestaService, CestaResponse } from '../services/cesta';
import { PedidoService } from '../services/pedido';

@Component({
    imports: [CommonModule],
    selector: 'app-cesta',
    styleUrl: './cesta.css',
    templateUrl: './cesta.html',
})
export class Cesta {

    lista: ItemCesta[] = [];
    total: number = 0;

    carregando: boolean = true;
    mensagem: string = '';

    finalizando: boolean = false;
    pedidoFinalizado: Pedido | null = null;

    constructor(
        @Inject(PLATFORM_ID) private platformId: Object,
        private cestaService: CestaService,
        private pedidoService: PedidoService,
        private router: Router,
        private cdr: ChangeDetectorRef
    ) { }

    ngOnInit(): void {

        if (isPlatformBrowser(this.platformId)) {
            this.carregarCesta();
        }
    }

    carregarCesta(): void {

        this.executar(
            this.cestaService.listar()
        );
    }

    aumentarQuantidade(item: ItemCesta): void {

        if (
            this.carregando ||
            this.finalizando ||
            item.quantidade >= item.produto.estoque
        ) {
            return;
        }

        this.executar(
            this.cestaService.atualizar(
                item.id,
                item.quantidade + 1
            )
        );
    }

    diminuirQuantidade(item: ItemCesta): void {

        if (
            this.carregando ||
            this.finalizando ||
            item.quantidade <= 1
        ) {
            return;
        }

        this.executar(
            this.cestaService.atualizar(
                item.id,
                item.quantidade - 1
            )
        );
    }

    removerItem(item: ItemCesta): void {

        if (this.carregando || this.finalizando) {
            return;
        }

        this.executar(
            this.cestaService.remover(item.id)
        );
    }

    limparCesta(): void {

        if (this.carregando || this.finalizando) {
            return;
        }

        if (!confirm('Deseja limpar toda a cesta?')) {
            return;
        }

        this.executar(
            this.cestaService.limpar()
        );
    }

    finalizarCompra(): void {

        if (this.finalizando || this.carregando) {
            return;
        }

        if (this.lista.length === 0) {

            this.mensagem = 'A cesta está vazia.';
            return;
        }

        if (!confirm('Deseja finalizar esta compra?')) {
            return;
        }

        this.finalizando = true;
        this.mensagem = '';

        this.pedidoService.finalizarCompra().subscribe({

            next: (pedido) => {

                this.pedidoFinalizado = pedido;

                this.lista = [];
                this.total = 0;

                this.finalizando = false;

                this.cdr.markForCheck();
            },

            error: (erro) => {

                this.finalizando = false;

                if (erro.status === 401) {

                    this.router.navigate(['/login']);

                } else {

                    this.mensagem =
                        erro.error?.mensagem ||
                        'Não foi possível finalizar a compra.';
                }

                this.cdr.markForCheck();
            }

        });
    }

    continuarComprando(): void {

        this.router.navigate(['/vitrine']);
    }

    private executar(
        requisicao: Observable<CestaResponse>
    ): void {

        this.carregando = true;
        this.mensagem = '';

        requisicao.subscribe({

            next: (cesta) => {

                this.lista = cesta.itens;
                this.total = cesta.total;

                this.carregando = false;

                this.cdr.markForCheck();
            },

            error: (erro) => {

                this.carregando = false;

                if (erro.status === 401) {

                    this.lista = [];
                    this.total = 0;

                    this.router.navigate(['/login']);

                } else {

                    this.mensagem =
                        erro.error?.mensagem ||
                        'Não foi possível atualizar a cesta.';
                }

                this.cdr.markForCheck();
            }

        });
    }
}