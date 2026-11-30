import { Component, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, Router } from '@angular/router';
import { CommonModule } from '@angular/common';

import {
    RecuperacaoSenhaService
} from '../services/recuperacao-senha';

@Component({
    selector: 'app-esqueci-senha',
    imports: [FormsModule, RouterLink, CommonModule],
    templateUrl: './esqueci-senha.html',
    styleUrl: './esqueci-senha.css'
})
export class EsqueciSenha {

    email: string = '';
    erro: string = '';
    carregando: boolean = false;

    constructor(
        private recuperacaoService: RecuperacaoSenhaService,
        private router: Router,
        private cdr: ChangeDetectorRef
    ) {}

    recuperarSenha(): void {

        if (this.carregando || !this.email.trim()) {
            return;
        }

        this.carregando = true;
        this.erro = '';

        this.recuperacaoService
            .recuperarSenha(this.email.trim())
            .subscribe({

                next: (resposta) => {

                    this.carregando = false;

                    this.router.navigate(['/redefinir-senha'], {
                        state: {
                            token: resposta.token
                        }
                    });
                },

                error: (erro) => {

                    this.carregando = false;

                    this.erro =
                        erro.error?.mensagem ||
                        'Não foi possível recuperar a senha.';

                    this.cdr.markForCheck();
                }
            });
    }
}