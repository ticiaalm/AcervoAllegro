import {
    Component,
    Inject,
    PLATFORM_ID,
    ChangeDetectorRef
} from '@angular/core';

import {
    CommonModule,
    isPlatformBrowser
} from '@angular/common';

import { Router } from '@angular/router';
import { Observable } from 'rxjs';

import { ItemCesta } from '../model/item-cesta';

import {
    CestaService,
    CestaResponse
} from '../services/cesta';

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

    constructor(
        @Inject(PLATFORM_ID) private platformId: Object,
        private cestaService: CestaService,
        private router: Router,
        private cdr: ChangeDetectorRef
    ) {}

    ngOnInit(): void {

        if (isPlatformBrowser(this.platformId)) {
            this.carregarCesta();
        }
    }

    carregarCesta(): void {

        this.executar(this.cestaService.listar());
    }

    aumentarQuantidade(item: ItemCesta): void {

        if (this.carregando) {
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

        if (this.carregando || item.quantidade <= 1) {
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

        if (this.carregando) {
            return;
        }

        this.executar(
            this.cestaService.remover(item.id)
        );
    }

    limparCesta(): void {

        if (this.carregando) {
            return;
        }

        if (!confirm("Deseja limpar toda a cesta?")) {
            return;
        }

        this.executar(
            this.cestaService.limpar()
        );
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
                        "Não foi possível atualizar a cesta.";
                }

                this.cdr.markForCheck();
            }

        });
    }
}