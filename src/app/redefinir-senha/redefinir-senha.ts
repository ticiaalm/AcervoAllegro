import {
    Component,
    ChangeDetectorRef,
    Inject,
    PLATFORM_ID
} from '@angular/core';

import {
    CommonModule,
    isPlatformBrowser
} from '@angular/common';

import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import {
    RecuperacaoSenhaService
} from '../services/recuperacao-senha';

@Component({
    selector: 'app-redefinir-senha',
    imports: [CommonModule, FormsModule, RouterLink],
    templateUrl: './redefinir-senha.html',
    styleUrl: './redefinir-senha.css'
})
export class RedefinirSenha {

    token: string = '';
    novaSenha: string = '';
    confirmarSenha: string = '';

    mensagem: string = '';
    erro: string = '';

    carregando: boolean = false;
    concluido: boolean = false;

    constructor(
        @Inject(PLATFORM_ID) private platformId: Object,
        private recuperacaoService: RecuperacaoSenhaService,
        private cdr: ChangeDetectorRef
    ) {}

    ngOnInit(): void {

        if (isPlatformBrowser(this.platformId)) {

            this.token = history.state?.token || '';

            if (!this.token) {
                this.erro = 'Solicitação de recuperação inválida.';
            }
        }
    }

    redefinirSenha(): void {

        if (this.carregando || this.concluido) {
            return;
        }

        this.erro = '';
        this.mensagem = '';

        if (!this.token) {

            this.erro = 'Token inválido.';
            return;
        }

        if (this.novaSenha.length < 8) {

            this.erro =
                'A senha deve possuir pelo menos 8 caracteres.';

            return;
        }

        if (this.novaSenha !== this.confirmarSenha) {

            this.erro = 'As senhas não coincidem.';
            return;
        }

        this.carregando = true;

        this.recuperacaoService
            .redefinirSenha(this.token, this.novaSenha)
            .subscribe({

                next: (resposta) => {

                    this.mensagem = resposta.mensagem;

                    this.concluido = true;
                    this.carregando = false;

                    this.novaSenha = '';
                    this.confirmarSenha = '';
                    this.token = '';

                    const estado = { ...history.state };
                    delete estado.token;

                    history.replaceState(
                        estado,
                        '',
                        window.location.href
                    );

                    this.cdr.markForCheck();
                },

                error: (erro) => {

                    this.carregando = false;

                    this.erro =
                        erro.error?.mensagem ||
                        'Não foi possível redefinir a senha.';

                    this.cdr.markForCheck();
                }
            });
    }
}