import { Component, ChangeDetectorRef } from '@angular/core';
import { RouterLink, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../services/auth';

@Component({
    imports: [
        RouterLink,
        FormsModule,
        CommonModule
    ],
    selector: 'app-login',
    styleUrl: './login.css',
    templateUrl: './login.html',
})
export class Login {

    email: string = '';
    senha: string = '';

    mensagem: string = '';
    carregando: boolean = false;

    constructor(
        private authService: AuthService,
        private router: Router,
        private cdr: ChangeDetectorRef
    ) {}

    entrar(): void {

        if (this.carregando) {
            return;
        }

        this.mensagem = '';

        if (
            this.email.trim() === '' ||
            this.senha.trim() === ''
        ) {
            this.mensagem = 'Preencha todos os campos.';
            return;
        }

        this.carregando = true;

        this.authService.login(
            this.email.trim(),
            this.senha
        ).subscribe({

            next: (cliente) => {

                this.carregando = false;
                this.senha = '';

                this.router.navigate(['/vitrine']);
            },

            error: (erro) => {

                this.carregando = false;

                this.mensagem =
                    erro.error?.mensagem ||
                    (erro.status === 401
                        ? 'E-mail ou senha incorretos.'
                        : 'Não foi possível realizar o login.');

                this.cdr.markForCheck();
            }

        });
    }
}